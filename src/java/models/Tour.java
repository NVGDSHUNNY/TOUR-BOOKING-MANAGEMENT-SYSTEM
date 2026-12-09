package models;

import java.math.BigDecimal;

public class Tour {
    private int tourId;
    private int categoryId;
    private String categoryName;
    private String categoryIcon;
    private String title;
    private String shortDesc;
    private String itineraryDetail;
    private String departureLocation;
    private String destination;
    private int durationDays;
    private BigDecimal priceAdult;
    private BigDecimal priceChild;
    private String mainImage;
    private String highlights;        // "||" separated
    private String includesServices;  // "||" separated
    private String excludesServices;  // "||" separated
    private boolean active;
    private int maxParticipants = 30;
    // Stats
    private double avgRating;
    private int reviewCount;
    private int availableSchedules;

    public Tour() {}

    public int getTourId() { return tourId; }
    public void setTourId(int tourId) { this.tourId = tourId; }
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getCategoryIcon() { return categoryIcon; }
    public void setCategoryIcon(String categoryIcon) { this.categoryIcon = categoryIcon; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getShortDesc() { return shortDesc; }
    public void setShortDesc(String shortDesc) { this.shortDesc = shortDesc; }
    public String getItineraryDetail() { return itineraryDetail; }
    public void setItineraryDetail(String itineraryDetail) { this.itineraryDetail = itineraryDetail; }
    public String getDepartureLocation() { return departureLocation; }
    public void setDepartureLocation(String departureLocation) { this.departureLocation = departureLocation; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public int getDurationDays() { return durationDays; }
    public void setDurationDays(int durationDays) { this.durationDays = durationDays; }
    public BigDecimal getPriceAdult() { return priceAdult; }
    public void setPriceAdult(BigDecimal priceAdult) { this.priceAdult = priceAdult; }
    public BigDecimal getPriceChild() { return priceChild; }
    public void setPriceChild(BigDecimal priceChild) { this.priceChild = priceChild; }
    public String getMainImage() { return mainImage; }
    public void setMainImage(String mainImage) { this.mainImage = mainImage; }
    public String getHighlights() { return highlights; }
    public void setHighlights(String highlights) { this.highlights = highlights; }
    public String getIncludesServices() { return includesServices; }
    public void setIncludesServices(String includesServices) { this.includesServices = includesServices; }
    public String getExcludesServices() { return excludesServices; }
    public void setExcludesServices(String excludesServices) { this.excludesServices = excludesServices; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public double getAvgRating() { return avgRating; }
    public void setAvgRating(double avgRating) { this.avgRating = avgRating; }
    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }
    public int getAvailableSchedules() { return availableSchedules; }
    public void setAvailableSchedules(int availableSchedules) { this.availableSchedules = availableSchedules; }
    public int getMaxParticipants() { return maxParticipants; }
    public void setMaxParticipants(int maxParticipants) { this.maxParticipants = maxParticipants; }

    public String[] getHighlightArray() {
        if (highlights == null || highlights.isEmpty()) return new String[0];
        return highlights.split("\\|\\|");
    }

    public String[] getIncludesArray() {
        if (includesServices == null || includesServices.isEmpty()) return new String[0];
        return includesServices.split("\\|\\|");
    }

    public String[] getExcludesArray() {
        if (excludesServices == null || excludesServices.isEmpty()) return new String[0];
        return excludesServices.split("\\|\\|");
    }

    public String getItineraryDayArray() {
        return itineraryDetail; // return raw, split by || in JSP
    }
}
