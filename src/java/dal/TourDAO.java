package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import models.Category;
import models.Tour;
import models.TourSchedule;

public class TourDAO extends DBContext {

    public List<Tour> getTopFeaturedTours(int limit) {
        List<Tour> list = new ArrayList<>();
        String sql = "SELECT TOP (?) t.*, c.category_name, c.icon_class, " +
                     "ISNULL(AVG(CAST(r.rating AS FLOAT)), 0) AS avg_rating, " +
                     "COUNT(r.review_id) AS review_count " +
                     "FROM TOURS t " +
                     "JOIN CATEGORIES c ON t.category_id = c.category_id " +
                     "LEFT JOIN REVIEWS r ON t.tour_id = r.tour_id AND r.is_visible = 1 " +
                     "WHERE t.is_active = 1 " +
                     "GROUP BY t.tour_id, t.category_id, t.title, t.short_desc, t.itinerary_detail, " +
                     "t.departure_location, t.destination, t.duration_days, t.price_adult, t.price_child, " +
                     "t.main_image, t.highlights, t.includes_services, t.excludes_services, t.is_active, " +
                     "t.created_at, t.updated_at, c.category_name, c.icon_class " +
                     "ORDER BY t.tour_id DESC";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapTour(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Tour> searchTours(String keyword, int categoryId, String priceRange, String sortBy) {
        return searchTours(keyword, categoryId, priceRange, null, null, sortBy);
    }

    public List<Tour> searchTours(String keyword, int categoryId, String priceRange, Double minPrice, Double maxPrice, String sortBy) {
        List<Tour> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT t.*, c.category_name, c.icon_class, " +
            "ISNULL(AVG(CAST(r.rating AS FLOAT)), 0) AS avg_rating, " +
            "COUNT(r.review_id) AS review_count " +
            "FROM TOURS t " +
            "JOIN CATEGORIES c ON t.category_id = c.category_id " +
            "LEFT JOIN REVIEWS r ON t.tour_id = r.tour_id AND r.is_visible = 1 " +
            "WHERE t.is_active = 1 "
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (t.title LIKE ? OR t.destination LIKE ? OR t.departure_location LIKE ?) ");
            String kw = "%" + keyword.trim() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (categoryId > 0) {
            sql.append("AND t.category_id = ? ");
            params.add(categoryId);
        }

        // 1. Kiểm tra lọc theo giá tùy chỉnh (minPrice / maxPrice)
        boolean hasCustomPrice = false;
        if (minPrice != null && minPrice > 0) {
            sql.append("AND t.price_adult >= ? ");
            params.add(minPrice);
            hasCustomPrice = true;
        }
        if (maxPrice != null && maxPrice > 0) {
            sql.append("AND t.price_adult <= ? ");
            params.add(maxPrice);
            hasCustomPrice = true;
        }

        // 2. Nếu không có giá tùy chỉnh, kiểm tra các khoảng giá có sẵn (priceRange)
        if (!hasCustomPrice && priceRange != null && !priceRange.trim().isEmpty()) {
            String pr = priceRange.trim().toLowerCase();
            switch (pr) {
                case "under_3m", "under3m", "duoi_3m", "<3m" -> {
                    sql.append("AND t.price_adult < 3000000 ");
                }
                case "3m_6m", "3m-6m", "3_6m" -> {
                    sql.append("AND t.price_adult >= 3000000 AND t.price_adult <= 6000000 ");
                }
                case "6m_10m", "6m-10m", "6_10m" -> {
                    sql.append("AND t.price_adult >= 6000000 AND t.price_adult <= 10000000 ");
                }
                case "above_10m", "over10m", "over_10m", "tren_10m", ">10m" -> {
                    sql.append("AND t.price_adult > 10000000 ");
                }
            }
        }

        sql.append("GROUP BY t.tour_id, t.category_id, t.title, t.short_desc, t.itinerary_detail, ")
           .append("t.departure_location, t.destination, t.duration_days, t.price_adult, t.price_child, ")
           .append("t.main_image, t.highlights, t.includes_services, t.excludes_services, t.is_active, ")
           .append("t.created_at, t.updated_at, c.category_name, c.icon_class ");

        if ("price_asc".equalsIgnoreCase(sortBy)) {
            sql.append("ORDER BY t.price_adult ASC");
        } else if ("price_desc".equalsIgnoreCase(sortBy)) {
            sql.append("ORDER BY t.price_adult DESC");
        } else if ("duration".equalsIgnoreCase(sortBy) || "duration_asc".equalsIgnoreCase(sortBy)) {
            sql.append("ORDER BY t.duration_days ASC");
        } else if ("duration_desc".equalsIgnoreCase(sortBy)) {
            sql.append("ORDER BY t.duration_days DESC");
        } else {
            sql.append("ORDER BY t.tour_id DESC");
        }

        try {
            PreparedStatement ps = connection.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapTour(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Tour> getAllToursForAdmin() {
        List<Tour> list = new ArrayList<>();
        String sql = "SELECT t.*, c.category_name, c.icon_class, " +
                     "ISNULL(AVG(CAST(r.rating AS FLOAT)), 0) AS avg_rating, " +
                     "COUNT(r.review_id) AS review_count " +
                     "FROM TOURS t " +
                     "JOIN CATEGORIES c ON t.category_id = c.category_id " +
                     "LEFT JOIN REVIEWS r ON t.tour_id = r.tour_id AND r.is_visible = 1 " +
                     "GROUP BY t.tour_id, t.category_id, t.title, t.short_desc, t.itinerary_detail, " +
                     "t.departure_location, t.destination, t.duration_days, t.price_adult, t.price_child, " +
                     "t.main_image, t.highlights, t.includes_services, t.excludes_services, t.is_active, " +
                     "t.created_at, t.updated_at, c.category_name, c.icon_class " +
                     "ORDER BY t.created_at DESC";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapTour(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Tour getTourById(int tourId) {
        String sql = "SELECT t.*, c.category_name, c.icon_class, " +
                     "ISNULL(AVG(CAST(r.rating AS FLOAT)), 0) AS avg_rating, " +
                     "COUNT(r.review_id) AS review_count " +
                     "FROM TOURS t " +
                     "JOIN CATEGORIES c ON t.category_id = c.category_id " +
                     "LEFT JOIN REVIEWS r ON t.tour_id = r.tour_id AND r.is_visible = 1 " +
                     "WHERE t.tour_id = ? " +
                     "GROUP BY t.tour_id, t.category_id, t.title, t.short_desc, t.itinerary_detail, " +
                     "t.departure_location, t.destination, t.duration_days, t.price_adult, t.price_child, " +
                     "t.main_image, t.highlights, t.includes_services, t.excludes_services, t.is_active, " +
                     "t.created_at, t.updated_at, c.category_name, c.icon_class";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, tourId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapTour(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public int createTour(Tour t) {
        String sql = "INSERT INTO TOURS (category_id, title, short_desc, itinerary_detail, departure_location, " +
                     "destination, duration_days, price_adult, price_child, main_image, highlights, " +
                     "includes_services, excludes_services, is_active) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1)";
        try {
            PreparedStatement ps = connection.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, t.getCategoryId());
            ps.setString(2, t.getTitle());
            ps.setString(3, t.getShortDesc());
            ps.setString(4, t.getItineraryDetail());
            ps.setString(5, t.getDepartureLocation());
            ps.setString(6, t.getDestination());
            ps.setInt(7, t.getDurationDays());
            ps.setBigDecimal(8, t.getPriceAdult());
            ps.setBigDecimal(9, t.getPriceChild());
            ps.setString(10, t.getMainImage());
            ps.setString(11, t.getHighlights());
            ps.setString(12, t.getIncludesServices());
            ps.setString(13, t.getExcludesServices());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean updateTour(Tour t) {
        String sql = "UPDATE TOURS SET category_id=?, title=?, short_desc=?, itinerary_detail=?, " +
                     "departure_location=?, destination=?, duration_days=?, price_adult=?, price_child=?, " +
                     "main_image=?, highlights=?, includes_services=?, excludes_services=?, " +
                     "is_active=?, updated_at=GETDATE() WHERE tour_id=?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, t.getCategoryId());
            ps.setString(2, t.getTitle());
            ps.setString(3, t.getShortDesc());
            ps.setString(4, t.getItineraryDetail());
            ps.setString(5, t.getDepartureLocation());
            ps.setString(6, t.getDestination());
            ps.setInt(7, t.getDurationDays());
            ps.setBigDecimal(8, t.getPriceAdult());
            ps.setBigDecimal(9, t.getPriceChild());
            ps.setString(10, t.getMainImage());
            ps.setString(11, t.getHighlights());
            ps.setString(12, t.getIncludesServices());
            ps.setString(13, t.getExcludesServices());
            ps.setBoolean(14, t.isActive());
            ps.setInt(15, t.getTourId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean toggleTourStatus(int tourId) {
        String sql = "UPDATE TOURS SET is_active = CASE WHEN is_active = 1 THEN 0 ELSE 1 END WHERE tour_id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, tourId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        String sql = "SELECT * FROM CATEGORIES WHERE is_active = 1";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Category c = new Category(rs.getInt("category_id"), rs.getString("category_name"), rs.getString("description"));
                list.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<TourSchedule> getSchedulesByTourId(int tourId) {
        List<TourSchedule> list = new ArrayList<>();
        String sql = "SELECT s.schedule_id, s.tour_id, s.guide_id, s.departure_date, s.return_date, s.max_slots, s.trip_status, " +
                     "ISNULL((SELECT SUM(adult_count + child_count) FROM BOOKINGS b WHERE b.schedule_id = s.schedule_id AND b.status != 'CANCELLED'), 0) AS booked_slots, " +
                     "u.full_name as guide_name FROM TOUR_SCHEDULES s " +
                     "LEFT JOIN USERS u ON s.guide_id = u.user_id " +
                     "WHERE s.tour_id = ? AND s.departure_date >= CAST(GETDATE() AS DATE) " +
                     "AND s.trip_status NOT IN ('CANCELLED', 'COMPLETED') " +
                     "ORDER BY s.departure_date ASC";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, tourId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapSchedule(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<TourSchedule> getAllSchedules() {
        List<TourSchedule> list = new ArrayList<>();
        String sql = "SELECT s.schedule_id, s.tour_id, s.guide_id, s.departure_date, s.return_date, s.max_slots, s.trip_status, " +
                     "ISNULL((SELECT SUM(adult_count + child_count) FROM BOOKINGS b WHERE b.schedule_id = s.schedule_id AND b.status != 'CANCELLED'), 0) AS booked_slots, " +
                     "t.title as tour_title, u.full_name as guide_name " +
                     "FROM TOUR_SCHEDULES s " +
                     "JOIN TOURS t ON s.tour_id = t.tour_id " +
                     "LEFT JOIN USERS u ON s.guide_id = u.user_id " +
                     "ORDER BY s.departure_date DESC";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                TourSchedule s = mapSchedule(rs);
                s.setTourTitle(rs.getString("tour_title"));
                list.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public TourSchedule getScheduleById(int scheduleId) {
        String sql = "SELECT s.schedule_id, s.tour_id, s.guide_id, s.departure_date, s.return_date, s.max_slots, s.trip_status, " +
                     "ISNULL((SELECT SUM(adult_count + child_count) FROM BOOKINGS b WHERE b.schedule_id = s.schedule_id AND b.status != 'CANCELLED'), 0) AS booked_slots, " +
                     "t.title as tour_title, u.full_name as guide_name " +
                     "FROM TOUR_SCHEDULES s " +
                     "JOIN TOURS t ON s.tour_id = t.tour_id " +
                     "LEFT JOIN USERS u ON s.guide_id = u.user_id " +
                     "WHERE s.schedule_id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, scheduleId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                TourSchedule s = mapSchedule(rs);
                s.setTourTitle(rs.getString("tour_title"));
                return s;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<TourSchedule> getSchedulesByGuideId(int guideId) {
        List<TourSchedule> list = new ArrayList<>();
        String sql = "SELECT s.schedule_id, s.tour_id, s.guide_id, s.departure_date, s.return_date, s.max_slots, s.trip_status, " +
                     "ISNULL((SELECT SUM(adult_count + child_count) FROM BOOKINGS b WHERE b.schedule_id = s.schedule_id AND b.status != 'CANCELLED'), 0) AS booked_slots, " +
                     "t.title as tour_title, u.full_name as guide_name " +
                     "FROM TOUR_SCHEDULES s " +
                     "JOIN TOURS t ON s.tour_id = t.tour_id " +
                     "LEFT JOIN USERS u ON s.guide_id = u.user_id " +
                     "WHERE s.guide_id = ? ORDER BY s.departure_date ASC";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, guideId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                TourSchedule s = mapSchedule(rs);
                s.setTourTitle(rs.getString("tour_title"));
                list.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean createSchedule(int tourId, Integer guideId, String departureDate, String returnDate, int maxSlots) {
        String sql = "INSERT INTO TOUR_SCHEDULES (tour_id, guide_id, departure_date, return_date, max_slots, booked_slots, trip_status) " +
                     "VALUES (?, ?, ?, ?, ?, 0, 'NOT_STARTED')";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, tourId);
            if (guideId != null && guideId > 0) ps.setInt(2, guideId); else ps.setNull(2, java.sql.Types.INTEGER);
            ps.setString(3, departureDate);
            ps.setString(4, returnDate);
            ps.setInt(5, maxSlots);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateSchedule(int scheduleId, int tourId, Integer guideId, String departureDate, String returnDate, int maxSlots, String tripStatus) {
        String sql = "UPDATE TOUR_SCHEDULES SET tour_id = ?, guide_id = ?, departure_date = ?, return_date = ?, max_slots = ?, trip_status = ? WHERE schedule_id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, tourId);
            if (guideId != null && guideId > 0) ps.setInt(2, guideId); else ps.setNull(2, java.sql.Types.INTEGER);
            ps.setString(3, departureDate);
            ps.setString(4, returnDate);
            ps.setInt(5, maxSlots);
            ps.setString(6, (tripStatus != null && !tripStatus.isEmpty()) ? tripStatus : "NOT_STARTED");
            ps.setInt(7, scheduleId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public TourSchedule getGuideConflictSchedule(int guideId, String departureDate, String returnDate, Integer excludeScheduleId) {
        String sql = "SELECT s.schedule_id, s.tour_id, s.guide_id, s.departure_date, s.return_date, s.max_slots, s.trip_status, " +
                     "s.booked_slots, t.title AS tour_title, u.full_name AS guide_name " +
                     "FROM TOUR_SCHEDULES s " +
                     "JOIN TOURS t ON s.tour_id = t.tour_id " +
                     "JOIN USERS u ON s.guide_id = u.user_id " +
                     "WHERE s.guide_id = ? " +
                     "AND s.trip_status NOT IN ('CANCELLED', 'COMPLETED') " +
                     "AND (s.departure_date <= ? AND s.return_date >= ?) ";
        if (excludeScheduleId != null && excludeScheduleId > 0) {
            sql += "AND s.schedule_id != ? ";
        }
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, guideId);
            ps.setString(2, returnDate);
            ps.setString(3, departureDate);
            if (excludeScheduleId != null && excludeScheduleId > 0) {
                ps.setInt(4, excludeScheduleId);
            }
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                TourSchedule s = mapSchedule(rs);
                s.setTourTitle(rs.getString("tour_title"));
                return s;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean isGuideBusy(int guideId, String departureDate, String returnDate, Integer excludeScheduleId) {
        return getGuideConflictSchedule(guideId, departureDate, returnDate, excludeScheduleId) != null;
    }

    public boolean updateScheduleStatus(int scheduleId, String status) {
        String sql = "UPDATE TOUR_SCHEDULES SET trip_status = ? WHERE schedule_id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, scheduleId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int countActiveTours() {
        String sql = "SELECT COUNT(*) FROM TOURS WHERE is_active = 1";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Tour mapTour(ResultSet rs) throws SQLException {
        Tour t = new Tour();
        t.setTourId(rs.getInt("tour_id"));
        t.setCategoryId(rs.getInt("category_id"));
        t.setTitle(rs.getString("title"));
        t.setShortDesc(rs.getString("short_desc"));
        t.setItineraryDetail(rs.getString("itinerary_detail"));
        t.setDepartureLocation(rs.getString("departure_location"));
        t.setDestination(rs.getString("destination"));
        t.setDurationDays(rs.getInt("duration_days"));
        t.setPriceAdult(rs.getBigDecimal("price_adult"));
        t.setPriceChild(rs.getBigDecimal("price_child"));
        t.setMainImage(rs.getString("main_image"));
        t.setActive(rs.getBoolean("is_active"));
        try { t.setHighlights(rs.getString("highlights")); } catch (SQLException ignored) {}
        try { t.setIncludesServices(rs.getString("includes_services")); } catch (SQLException ignored) {}
        try { t.setExcludesServices(rs.getString("excludes_services")); } catch (SQLException ignored) {}
        try { t.setCategoryName(rs.getString("category_name")); } catch (SQLException ignored) {}
        try { t.setCategoryIcon(rs.getString("icon_class")); } catch (SQLException ignored) {}
        try { t.setAvgRating(rs.getDouble("avg_rating")); } catch (SQLException ignored) {}
        try { t.setReviewCount(rs.getInt("review_count")); } catch (SQLException ignored) {}
        return t;
    }

    private TourSchedule mapSchedule(ResultSet rs) throws SQLException {
        TourSchedule s = new TourSchedule();
        s.setScheduleId(rs.getInt("schedule_id"));
        s.setTourId(rs.getInt("tour_id"));
        s.setDepartureDate(rs.getDate("departure_date"));
        s.setReturnDate(rs.getDate("return_date"));
        s.setMaxSlots(rs.getInt("max_slots"));
        s.setBookedSlots(rs.getInt("booked_slots"));
        s.setTripStatus(rs.getString("trip_status"));
        try { s.setGuideName(rs.getString("guide_name")); } catch (SQLException ignored) {}
        try { s.setGuideId(rs.getInt("guide_id")); } catch (SQLException ignored) {}
        return s;
    }
}
