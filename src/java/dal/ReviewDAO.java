package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import models.Review;

public class ReviewDAO extends DBContext {

    public boolean createReview(int bookingId, int tourId, int userId, int rating, Integer guideRating, String comment) {
        String sql = "INSERT INTO REVIEWS (booking_id, tour_id, user_id, rating, guide_rating, comment) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, bookingId);
            ps.setInt(2, tourId);
            ps.setInt(3, userId);
            ps.setInt(4, rating);
            if (guideRating != null) ps.setInt(5, guideRating);
            else ps.setNull(5, java.sql.Types.INTEGER);
            ps.setString(6, comment);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Review> getReviewsByTourId(int tourId) {
        List<Review> list = new ArrayList<>();
        String sql = "SELECT r.*, u.full_name as user_full_name, u.avatar as user_avatar " +
                     "FROM REVIEWS r " +
                     "JOIN USERS u ON r.user_id = u.user_id " +
                     "WHERE r.tour_id = ? AND r.is_visible = 1 " +
                     "ORDER BY r.created_at DESC";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, tourId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapReview(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Review> getAllReviews() {
        List<Review> list = new ArrayList<>();
        String sql = "SELECT r.*, u.full_name as user_full_name, u.avatar as user_avatar, " +
                     "t.title as tour_title " +
                     "FROM REVIEWS r " +
                     "JOIN USERS u ON r.user_id = u.user_id " +
                     "JOIN TOURS t ON r.tour_id = t.tour_id " +
                     "ORDER BY r.created_at DESC";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Review rv = mapReview(rs);
                try { rv.setTourTitle(rs.getString("tour_title")); } catch (SQLException ignored) {}
                list.add(rv);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean hasUserReviewedBooking(int bookingId, int userId) {
        String sql = "SELECT COUNT(*) FROM REVIEWS WHERE booking_id = ? AND user_id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, bookingId);
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean toggleReviewVisibility(int reviewId) {
        String sql = "UPDATE REVIEWS SET is_visible = CASE WHEN is_visible = 1 THEN 0 ELSE 1 END WHERE review_id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, reviewId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public double getAvgRatingByTour(int tourId) {
        String sql = "SELECT ISNULL(AVG(CAST(rating AS FLOAT)), 0) FROM REVIEWS WHERE tour_id = ? AND is_visible = 1";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, tourId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public models.RatingSummary getRatingSummaryByTour(int tourId) {
        models.RatingSummary s = new models.RatingSummary();
        String sql = "SELECT " +
                     "  COUNT(*) as total_reviews, " +
                     "  ISNULL(AVG(CAST(rating AS FLOAT)), 5.0) as avg_rating, " +
                     "  ISNULL(AVG(CAST(guide_rating AS FLOAT)), 5.0) as avg_guide_rating, " +
                     "  SUM(CASE WHEN rating = 5 THEN 1 ELSE 0 END) as s5, " +
                     "  SUM(CASE WHEN rating = 4 THEN 1 ELSE 0 END) as s4, " +
                     "  SUM(CASE WHEN rating = 3 THEN 1 ELSE 0 END) as s3, " +
                     "  SUM(CASE WHEN rating = 2 THEN 1 ELSE 0 END) as s2, " +
                     "  SUM(CASE WHEN rating = 1 THEN 1 ELSE 0 END) as s1 " +
                     "FROM REVIEWS WHERE tour_id = ? AND is_visible = 1";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, tourId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                s.setTotalReviews(rs.getInt("total_reviews"));
                s.setAvgRating(rs.getDouble("avg_rating"));
                s.setAvgGuideRating(rs.getDouble("avg_guide_rating"));
                s.setStar5Count(rs.getInt("s5"));
                s.setStar4Count(rs.getInt("s4"));
                s.setStar3Count(rs.getInt("s3"));
                s.setStar2Count(rs.getInt("s2"));
                s.setStar1Count(rs.getInt("s1"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return s;
    }

    private Review mapReview(ResultSet rs) throws SQLException {
        Review r = new Review();
        r.setReviewId(rs.getInt("review_id"));
        r.setBookingId(rs.getInt("booking_id"));
        r.setTourId(rs.getInt("tour_id"));
        r.setUserId(rs.getInt("user_id"));
        r.setRating(rs.getInt("rating"));
        int gr = rs.getInt("guide_rating");
        if (!rs.wasNull()) r.setGuideRating(gr);
        r.setComment(rs.getString("comment"));
        r.setVisible(rs.getBoolean("is_visible"));
        r.setCreatedAt(rs.getTimestamp("created_at"));
        try { r.setUserFullName(rs.getString("user_full_name")); } catch (SQLException ignored) {}
        try { r.setUserAvatar(rs.getString("user_avatar")); } catch (SQLException ignored) {}
        return r;
    }
}
