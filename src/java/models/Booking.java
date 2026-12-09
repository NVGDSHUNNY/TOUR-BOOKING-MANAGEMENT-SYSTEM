package models;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Booking {
    private int bookingId;
    private String bookingCode;
    private int accountId;
    private int scheduleId;
    private int tourId;
    private Integer voucherId;
    private String tourTitle;
    private String tourMainImage;
    private String departureDate;
    private String returnDate;
    private String guideName;
    private Timestamp bookingDate;
    private int adultCount;
    private int childCount;
    private BigDecimal originalPrice;
    private BigDecimal discountAmount;
    private BigDecimal totalPrice;
    private String status; // "PENDING", "PAID", "COMPLETED", "CANCELLED", "REFUNDED"
    private String contactName;
    private String contactPhone;
    private String contactEmail;
    private String specialNotes;
    // Trip Status from Schedule (NOT_STARTED, IN_PROGRESS, COMPLETED, CANCELLED)
    private String tripStatus;
    // For reviews
    private boolean hasReview;
    private Integer reviewRating;
    private Integer reviewGuideRating;
    private String reviewComment;
    public Booking() {}

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public String getBookingCode() { return bookingCode; }
    public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }
    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }
    public int getScheduleId() { return scheduleId; }
    public void setScheduleId(int scheduleId) { this.scheduleId = scheduleId; }
    public int getTourId() { return tourId; }
    public void setTourId(int tourId) { this.tourId = tourId; }
    public Integer getVoucherId() { return voucherId; }
    public void setVoucherId(Integer voucherId) { this.voucherId = voucherId; }
    public String getTourTitle() { return tourTitle; }
    public void setTourTitle(String tourTitle) { this.tourTitle = tourTitle; }
    public String getTourMainImage() { return tourMainImage; }
    public void setTourMainImage(String tourMainImage) { this.tourMainImage = tourMainImage; }
    public String getDepartureDate() { return departureDate; }
    public void setDepartureDate(String departureDate) { this.departureDate = departureDate; }
    public String getReturnDate() { return returnDate; }
    public void setReturnDate(String returnDate) { this.returnDate = returnDate; }
    public String getGuideName() { return guideName; }
    public void setGuideName(String guideName) { this.guideName = guideName; }
    public Timestamp getBookingDate() { return bookingDate; }
    public void setBookingDate(Timestamp bookingDate) { this.bookingDate = bookingDate; }
    public int getAdultCount() { return adultCount; }
    public void setAdultCount(int adultCount) { this.adultCount = adultCount; }
    public int getChildCount() { return childCount; }
    public void setChildCount(int childCount) { this.childCount = childCount; }
    public BigDecimal getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(BigDecimal originalPrice) { this.originalPrice = originalPrice; }
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }
    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
    public String getSpecialNotes() { return specialNotes; }
    public void setSpecialNotes(String specialNotes) { this.specialNotes = specialNotes; }
    public boolean isHasReview() { return hasReview; }
    public void setHasReview(boolean hasReview) { this.hasReview = hasReview; }

    public String getTripStatus() { return tripStatus; }
    public void setTripStatus(String tripStatus) { this.tripStatus = tripStatus; }

    public Integer getReviewRating() { return reviewRating; }
    public void setReviewRating(Integer reviewRating) { this.reviewRating = reviewRating; }

    public Integer getReviewGuideRating() { return reviewGuideRating; }
    public void setReviewGuideRating(Integer reviewGuideRating) { this.reviewGuideRating = reviewGuideRating; }

    public String getReviewComment() { return reviewComment; }
    public void setReviewComment(String reviewComment) { this.reviewComment = reviewComment; }

    public boolean canReview() {
        boolean isPaid = "PAID".equalsIgnoreCase(status) || "CONFIRMED".equalsIgnoreCase(status);
        boolean isFinished = "COMPLETED".equalsIgnoreCase(tripStatus);
        return isPaid && isFinished && !hasReview;
    }

    public boolean isTripCompleted() {
        return "COMPLETED".equalsIgnoreCase(tripStatus);
    }

    public boolean isTripInProgress() {
        return "IN_PROGRESS".equalsIgnoreCase(tripStatus);
    }

    public boolean isTripNotStarted() {
        return "NOT_STARTED".equalsIgnoreCase(tripStatus) || tripStatus == null;
    }

    public String getTripStatusBadgeClass() {
        if (tripStatus == null) return "secondary";
        return switch (tripStatus.toUpperCase()) {
            case "COMPLETED" -> "success";
            case "IN_PROGRESS" -> "info";
            case "NOT_STARTED" -> "secondary";
            case "CANCELLED" -> "danger";
            default -> "secondary";
        };
    }

    public String getTripStatusLabel() {
        if (tripStatus == null) return "Sắp khởi hành";
        return switch (tripStatus.toUpperCase()) {
            case "COMPLETED" -> "Đã hoàn thành";
            case "IN_PROGRESS" -> "Đang diễn ra";
            case "NOT_STARTED" -> "Sắp khởi hành";
            case "CANCELLED" -> "Đã hủy tour";
            default -> tripStatus;
        };
    }

    public boolean canCancel() {
        return "PENDING".equalsIgnoreCase(status);
    }

    public String getStatusBadgeClass() {
        if (status == null) return "secondary";
        return switch (status.toUpperCase()) {
            case "PAID" -> "success";
            case "PENDING" -> "warning";
            case "COMPLETED" -> "primary";
            case "CANCELLED" -> "danger";
            case "REFUNDED" -> "info";
            default -> "secondary";
        };
    }

    public String getStatusLabel() {
        if (status == null) return "Không xác định";
        return switch (status.toUpperCase()) {
            case "PAID" -> "Đã thanh toán";
            case "PENDING" -> "Chờ thanh toán";
            case "COMPLETED" -> "Hoàn thành";
            case "CANCELLED" -> "Đã hủy";
            case "REFUNDED" -> "Đã hoàn tiền";
            default -> status;
        };
    }
}
