package models;

public class RatingSummary {
    private double avgRating;
    private double avgGuideRating;
    private int totalReviews;
    private int star5Count;
    private int star4Count;
    private int star3Count;
    private int star2Count;
    private int star1Count;

    public RatingSummary() {}

    public double getAvgRating() { return avgRating; }
    public void setAvgRating(double avgRating) { this.avgRating = avgRating; }

    public double getAvgGuideRating() { return avgGuideRating; }
    public void setAvgGuideRating(double avgGuideRating) { this.avgGuideRating = avgGuideRating; }

    public int getTotalReviews() { return totalReviews; }
    public void setTotalReviews(int totalReviews) { this.totalReviews = totalReviews; }

    public int getStar5Count() { return star5Count; }
    public void setStar5Count(int star5Count) { this.star5Count = star5Count; }

    public int getStar4Count() { return star4Count; }
    public void setStar4Count(int star4Count) { this.star4Count = star4Count; }

    public int getStar3Count() { return star3Count; }
    public void setStar3Count(int star3Count) { this.star3Count = star3Count; }

    public int getStar2Count() { return star2Count; }
    public void setStar2Count(int star2Count) { this.star2Count = star2Count; }

    public int getStar1Count() { return star1Count; }
    public void setStar1Count(int star1Count) { this.star1Count = star1Count; }

    public int getPct5() { return totalReviews > 0 ? (int) Math.round((star5Count * 100.0) / totalReviews) : 0; }
    public int getPct4() { return totalReviews > 0 ? (int) Math.round((star4Count * 100.0) / totalReviews) : 0; }
    public int getPct3() { return totalReviews > 0 ? (int) Math.round((star3Count * 100.0) / totalReviews) : 0; }
    public int getPct2() { return totalReviews > 0 ? (int) Math.round((star2Count * 100.0) / totalReviews) : 0; }
    public int getPct1() { return totalReviews > 0 ? (int) Math.round((star1Count * 100.0) / totalReviews) : 0; }

    public String getFormattedAvg() {
        return String.format(java.util.Locale.US, "%.1f", avgRating > 0 ? avgRating : 5.0);
    }
}
