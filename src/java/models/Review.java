package models;

import java.sql.Timestamp;

public class Review {
    private int reviewId;
    private int bookingId;
    private int tourId;
    private int userId;
    private String tourTitle;
    private String userFullName;
    private String userAvatar;
    private int rating;
    private Integer guideRating;
    private String comment;
    private boolean visible;
    private Timestamp createdAt;

    public Review() {}

    public int getReviewId() { return reviewId; }
    public void setReviewId(int reviewId) { this.reviewId = reviewId; }
    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public int getTourId() { return tourId; }
    public void setTourId(int tourId) { this.tourId = tourId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getTourTitle() { return tourTitle; }
    public void setTourTitle(String tourTitle) { this.tourTitle = tourTitle; }
    public String getUserFullName() { return userFullName; }
    public void setUserFullName(String userFullName) { this.userFullName = userFullName; }
    public String getUserAvatar() { return userAvatar; }
    public void setUserAvatar(String userAvatar) { this.userAvatar = userAvatar; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public Integer getGuideRating() { return guideRating; }
    public void setGuideRating(Integer guideRating) { this.guideRating = guideRating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public boolean isVisible() { return visible; }
    public void setVisible(boolean visible) { this.visible = visible; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getUserName() { return userFullName; }
    public void setUserName(String userName) { this.userFullName = userName; }

    public String getFirstInitial() {
        if (userFullName != null && !userFullName.trim().isEmpty()) {
            return userFullName.trim().substring(0, 1).toUpperCase();
        }
        return "K";
    }

    // Tiện ích render sao
    public String getStarHtml() {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            if (i <= rating) sb.append("★");
            else sb.append("☆");
        }
        return sb.toString();
    }
}
