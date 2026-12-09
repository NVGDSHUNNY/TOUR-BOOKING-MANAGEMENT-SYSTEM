package dal;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import models.Booking;

public class BookingDAO extends DBContext {

    public boolean createBooking(Booking b) {
        String insertBookingSql = "INSERT INTO BOOKINGS " +
            "(booking_code, user_id, schedule_id, voucher_id, adult_count, child_count, " +
            "original_price, discount_amount, total_price, status, " +
            "contact_name, contact_phone, contact_email, special_notes) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDING', ?, ?, ?, ?)";
        String updateSlotsSql = "UPDATE TOUR_SCHEDULES SET booked_slots = booked_slots + ? " +
            "WHERE schedule_id = ? AND (max_slots - booked_slots) >= ?";

        try {
            connection.setAutoCommit(false);

            int totalTickets = b.getAdultCount() + b.getChildCount();
            PreparedStatement psSlot = connection.prepareStatement(updateSlotsSql);
            psSlot.setInt(1, totalTickets);
            psSlot.setInt(2, b.getScheduleId());
            psSlot.setInt(3, totalTickets);
            int updated = psSlot.executeUpdate();
            if (updated == 0) {
                connection.rollback();
                return false;
            }

            PreparedStatement psBook = connection.prepareStatement(insertBookingSql,
                    java.sql.Statement.RETURN_GENERATED_KEYS);
            psBook.setString(1, b.getBookingCode());
            psBook.setInt(2, b.getAccountId());
            psBook.setInt(3, b.getScheduleId());
            if (b.getVoucherId() != null) psBook.setInt(4, b.getVoucherId());
            else psBook.setNull(4, java.sql.Types.INTEGER);
            psBook.setInt(5, b.getAdultCount());
            psBook.setInt(6, b.getChildCount());
            psBook.setBigDecimal(7, b.getOriginalPrice());
            psBook.setBigDecimal(8, b.getDiscountAmount() != null ? b.getDiscountAmount() : BigDecimal.ZERO);
            psBook.setBigDecimal(9, b.getTotalPrice());
            psBook.setString(10, b.getContactName());
            psBook.setString(11, b.getContactPhone());
            psBook.setString(12, b.getContactEmail());
            psBook.setString(13, b.getSpecialNotes());
            psBook.executeUpdate();

            // Update voucher used_count
            if (b.getVoucherId() != null) {
                PreparedStatement psVoucher = connection.prepareStatement(
                    "UPDATE VOUCHERS SET used_count = used_count + 1 WHERE voucher_id = ?");
                psVoucher.setInt(1, b.getVoucherId());
                psVoucher.executeUpdate();
            }

            connection.commit();
            return true;
        } catch (SQLException e) {
            try { connection.rollback(); } catch (SQLException ignored) {}
            e.printStackTrace();
        } finally {
            try { connection.setAutoCommit(true); } catch (SQLException ignored) {}
        }
        return false;
    }

    public String getBookingCodeByLastInsert() {
        // Helper method (optional)
        return null;
    }

    public Booking getBookingByCode(String bookingCode) {
        String sql = "SELECT b.*, t.tour_id, t.title as tour_title, t.main_image as tour_image, " +
                     "s.departure_date, s.return_date, s.trip_status, " +
                     "CASE " +
                     "    WHEN s.trip_status = 'COMPLETED' OR s.return_date <= CAST(GETDATE() AS DATE) THEN 'COMPLETED' " +
                     "    WHEN s.trip_status = 'IN_PROGRESS' OR (s.departure_date <= CAST(GETDATE() AS DATE) AND s.return_date > CAST(GETDATE() AS DATE)) THEN 'IN_PROGRESS' " +
                     "    ELSE s.trip_status " +
                     "END as effective_trip_status, " +
                     "u.full_name as guide_name, " +
                     "CASE WHEN rv.review_id IS NOT NULL THEN 1 ELSE 0 END as has_review, " +
                     "rv.rating as review_rating, rv.guide_rating as review_guide_rating, rv.comment as review_comment " +
                     "FROM BOOKINGS b " +
                     "JOIN TOUR_SCHEDULES s ON b.schedule_id = s.schedule_id " +
                     "JOIN TOURS t ON s.tour_id = t.tour_id " +
                     "LEFT JOIN USERS u ON s.guide_id = u.user_id " +
                     "LEFT JOIN REVIEWS rv ON rv.booking_id = b.booking_id " +
                     "WHERE b.booking_code = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, bookingCode);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapBooking(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Booking getBookingById(int bookingId) {
        String sql = "SELECT b.*, t.tour_id, t.title as tour_title, t.main_image as tour_image, " +
                     "s.departure_date, s.return_date, s.trip_status, " +
                     "CASE " +
                     "    WHEN s.trip_status = 'COMPLETED' OR s.return_date <= CAST(GETDATE() AS DATE) THEN 'COMPLETED' " +
                     "    WHEN s.trip_status = 'IN_PROGRESS' OR (s.departure_date <= CAST(GETDATE() AS DATE) AND s.return_date > CAST(GETDATE() AS DATE)) THEN 'IN_PROGRESS' " +
                     "    ELSE s.trip_status " +
                     "END as effective_trip_status, " +
                     "u.full_name as guide_name, " +
                     "CASE WHEN rv.review_id IS NOT NULL THEN 1 ELSE 0 END as has_review, " +
                     "rv.rating as review_rating, rv.guide_rating as review_guide_rating, rv.comment as review_comment " +
                     "FROM BOOKINGS b " +
                     "JOIN TOUR_SCHEDULES s ON b.schedule_id = s.schedule_id " +
                     "JOIN TOURS t ON s.tour_id = t.tour_id " +
                     "LEFT JOIN USERS u ON s.guide_id = u.user_id " +
                     "LEFT JOIN REVIEWS rv ON rv.booking_id = b.booking_id " +
                     "WHERE b.booking_id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapBooking(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Booking> getBookingsByAccountId(int accountId) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, t.tour_id, t.title as tour_title, t.main_image as tour_image, " +
                     "s.departure_date, s.return_date, s.trip_status, " +
                     "CASE " +
                     "    WHEN s.trip_status = 'COMPLETED' OR s.return_date <= CAST(GETDATE() AS DATE) THEN 'COMPLETED' " +
                     "    WHEN s.trip_status = 'IN_PROGRESS' OR (s.departure_date <= CAST(GETDATE() AS DATE) AND s.return_date > CAST(GETDATE() AS DATE)) THEN 'IN_PROGRESS' " +
                     "    ELSE s.trip_status " +
                     "END as effective_trip_status, " +
                     "u.full_name as guide_name, " +
                     "CASE WHEN rv.review_id IS NOT NULL THEN 1 ELSE 0 END as has_review, " +
                     "rv.rating as review_rating, rv.guide_rating as review_guide_rating, rv.comment as review_comment " +
                     "FROM BOOKINGS b " +
                     "JOIN TOUR_SCHEDULES s ON b.schedule_id = s.schedule_id " +
                     "JOIN TOURS t ON s.tour_id = t.tour_id " +
                     "LEFT JOIN USERS u ON s.guide_id = u.user_id " +
                     "LEFT JOIN REVIEWS rv ON rv.booking_id = b.booking_id " +
                     "WHERE b.user_id = ? ORDER BY b.booking_date DESC";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, accountId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapBooking(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, t.tour_id, t.title as tour_title, t.main_image as tour_image, " +
                     "s.departure_date, s.return_date, s.trip_status, " +
                     "CASE " +
                     "    WHEN s.trip_status = 'COMPLETED' OR s.return_date <= CAST(GETDATE() AS DATE) THEN 'COMPLETED' " +
                     "    WHEN s.trip_status = 'IN_PROGRESS' OR (s.departure_date <= CAST(GETDATE() AS DATE) AND s.return_date > CAST(GETDATE() AS DATE)) THEN 'IN_PROGRESS' " +
                     "    ELSE s.trip_status " +
                     "END as effective_trip_status, " +
                     "u.full_name as guide_name, " +
                     "CASE WHEN rv.review_id IS NOT NULL THEN 1 ELSE 0 END as has_review, " +
                     "rv.rating as review_rating, rv.guide_rating as review_guide_rating, rv.comment as review_comment " +
                     "FROM BOOKINGS b " +
                     "JOIN TOUR_SCHEDULES s ON b.schedule_id = s.schedule_id " +
                     "JOIN TOURS t ON s.tour_id = t.tour_id " +
                     "LEFT JOIN USERS u ON s.guide_id = u.user_id " +
                     "LEFT JOIN REVIEWS rv ON rv.booking_id = b.booking_id " +
                     "ORDER BY b.booking_date DESC";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapBooking(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Booking> getBookingsByScheduleId(int scheduleId) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, t.tour_id, t.title as tour_title, t.main_image as tour_image, " +
                     "s.departure_date, s.return_date, s.trip_status, " +
                     "CASE " +
                     "    WHEN s.trip_status = 'COMPLETED' OR s.return_date <= CAST(GETDATE() AS DATE) THEN 'COMPLETED' " +
                     "    WHEN s.trip_status = 'IN_PROGRESS' OR (s.departure_date <= CAST(GETDATE() AS DATE) AND s.return_date > CAST(GETDATE() AS DATE)) THEN 'IN_PROGRESS' " +
                     "    ELSE s.trip_status " +
                     "END as effective_trip_status, " +
                     "u.full_name as guide_name, " +
                     "CASE WHEN rv.review_id IS NOT NULL THEN 1 ELSE 0 END as has_review, " +
                     "rv.rating as review_rating, rv.guide_rating as review_guide_rating, rv.comment as review_comment " +
                     "FROM BOOKINGS b " +
                     "JOIN TOUR_SCHEDULES s ON b.schedule_id = s.schedule_id " +
                     "JOIN TOURS t ON s.tour_id = t.tour_id " +
                     "LEFT JOIN USERS u ON s.guide_id = u.user_id " +
                     "LEFT JOIN REVIEWS rv ON rv.booking_id = b.booking_id " +
                     "WHERE b.schedule_id = ? ORDER BY b.booking_date";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, scheduleId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapBooking(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateStatus(String bookingCode, String status) {
        String sql = "UPDATE BOOKINGS SET status = ? WHERE booking_code = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, status);
            ps.setString(2, bookingCode);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean cancelBooking(String bookingCode, int userId) {
        // Only allow cancel if booking belongs to user and is PENDING
        String checkSql = "SELECT schedule_id, adult_count + child_count as total_tickets FROM BOOKINGS " +
                          "WHERE booking_code = ? AND user_id = ? AND status = 'PENDING'";
        String cancelSql = "UPDATE BOOKINGS SET status = 'CANCELLED' WHERE booking_code = ? AND user_id = ?";
        String restoreSlotSql = "UPDATE TOUR_SCHEDULES SET booked_slots = booked_slots - ? WHERE schedule_id = ?";

        try {
            connection.setAutoCommit(false);
            PreparedStatement checkPs = connection.prepareStatement(checkSql);
            checkPs.setString(1, bookingCode);
            checkPs.setInt(2, userId);
            ResultSet rs = checkPs.executeQuery();
            if (!rs.next()) { connection.rollback(); return false; }
            int scheduleId = rs.getInt("schedule_id");
            int totalTickets = rs.getInt("total_tickets");

            PreparedStatement cancelPs = connection.prepareStatement(cancelSql);
            cancelPs.setString(1, bookingCode);
            cancelPs.setInt(2, userId);
            cancelPs.executeUpdate();

            PreparedStatement restorePs = connection.prepareStatement(restoreSlotSql);
            restorePs.setInt(1, totalTickets);
            restorePs.setInt(2, scheduleId);
            restorePs.executeUpdate();

            connection.commit();
            return true;
        } catch (SQLException e) {
            try { connection.rollback(); } catch (SQLException ignored) {}
            e.printStackTrace();
        } finally {
            try { connection.setAutoCommit(true); } catch (SQLException ignored) {}
        }
        return false;
    }

    public BigDecimal getTotalRevenue() {
        String sql = "SELECT ISNULL(SUM(total_price), 0) FROM BOOKINGS WHERE status IN ('PAID', 'COMPLETED')";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getBigDecimal(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }

    public int countBookingsByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM BOOKINGS WHERE status = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Booking mapBooking(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setBookingId(rs.getInt("booking_id"));
        b.setBookingCode(rs.getString("booking_code"));
        b.setAccountId(rs.getInt("user_id"));
        b.setScheduleId(rs.getInt("schedule_id"));
        b.setAdultCount(rs.getInt("adult_count"));
        b.setChildCount(rs.getInt("child_count"));
        b.setOriginalPrice(rs.getBigDecimal("original_price"));
        b.setDiscountAmount(rs.getBigDecimal("discount_amount"));
        b.setTotalPrice(rs.getBigDecimal("total_price"));
        b.setStatus(rs.getString("status"));
        b.setContactName(rs.getString("contact_name"));
        b.setContactPhone(rs.getString("contact_phone"));
        b.setContactEmail(rs.getString("contact_email"));
        b.setSpecialNotes(rs.getString("special_notes"));
        b.setBookingDate(rs.getTimestamp("booking_date"));
        try { b.setTourId(rs.getInt("tour_id")); } catch (SQLException ignored) {}
        try { b.setTourTitle(rs.getString("tour_title")); } catch (SQLException ignored) {}
        try { b.setTourMainImage(rs.getString("tour_image")); } catch (SQLException ignored) {}
        try { b.setDepartureDate(rs.getString("departure_date")); } catch (SQLException ignored) {}
        try { b.setReturnDate(rs.getString("return_date")); } catch (SQLException ignored) {}
        try { b.setGuideName(rs.getString("guide_name")); } catch (SQLException ignored) {}
        try { b.setHasReview(rs.getInt("has_review") == 1); } catch (SQLException ignored) {}
        try {
            String effTripStatus = rs.getString("effective_trip_status");
            if (effTripStatus != null && !effTripStatus.trim().isEmpty()) {
                b.setTripStatus(effTripStatus);
            } else {
                b.setTripStatus(rs.getString("trip_status"));
            }
        } catch (SQLException ignored) {}
        try {
            int rating = rs.getInt("review_rating");
            if (!rs.wasNull()) b.setReviewRating(rating);
        } catch (SQLException ignored) {}
        try {
            int guideRating = rs.getInt("review_guide_rating");
            if (!rs.wasNull()) b.setReviewGuideRating(guideRating);
        } catch (SQLException ignored) {}
        try {
            b.setReviewComment(rs.getString("review_comment"));
        } catch (SQLException ignored) {}
        try {
            int voucherId = rs.getInt("voucher_id");
            if (!rs.wasNull()) b.setVoucherId(voucherId);
        } catch (SQLException ignored) {}
        return b;
    }
}
