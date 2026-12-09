package models;

import java.math.BigDecimal;

public class Voucher {
    private int voucherId;
    private String code;
    private String description;
    private String discountType; // "PERCENT" or "FIXED"
    private BigDecimal discountValue;
    private BigDecimal minOrderValue;
    private BigDecimal maxDiscount;
    private int usageLimit;
    private int usedCount;
    private String startDate;
    private String endDate;
    private boolean active;

    public Voucher() {}

    public int getVoucherId() { return voucherId; }
    public void setVoucherId(int voucherId) { this.voucherId = voucherId; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDiscountType() { return discountType; }
    public void setDiscountType(String discountType) { this.discountType = discountType; }
    public BigDecimal getDiscountValue() { return discountValue; }
    public void setDiscountValue(BigDecimal discountValue) { this.discountValue = discountValue; }
    public BigDecimal getMinOrderValue() { return minOrderValue; }
    public void setMinOrderValue(BigDecimal minOrderValue) { this.minOrderValue = minOrderValue; }
    public BigDecimal getMaxDiscount() { return maxDiscount; }
    public void setMaxDiscount(BigDecimal maxDiscount) { this.maxDiscount = maxDiscount; }
    public int getUsageLimit() { return usageLimit; }
    public void setUsageLimit(int usageLimit) { this.usageLimit = usageLimit; }
    public int getUsedCount() { return usedCount; }
    public void setUsedCount(int usedCount) { this.usedCount = usedCount; }
    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public String getVoucherCode() { return code; }
    public void setVoucherCode(String code) { this.code = code; }

    public BigDecimal getMaxDiscountAmount() { return maxDiscount; }
    public void setMaxDiscountAmount(BigDecimal maxDiscount) { this.maxDiscount = maxDiscount; }

    /**
     * Tính số tiền giảm thực tế dựa trên giá trị đơn hàng theo tỷ lệ phần trăm (%)
     */
    public BigDecimal calculateDiscount(BigDecimal orderAmount) {
        if (orderAmount == null || minOrderValue == null || orderAmount.compareTo(minOrderValue) < 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal pct = (discountValue != null) ? discountValue : BigDecimal.ZERO;
        BigDecimal discount = orderAmount.multiply(pct).divide(BigDecimal.valueOf(100));
        if (maxDiscount != null && maxDiscount.compareTo(BigDecimal.ZERO) > 0 && discount.compareTo(maxDiscount) > 0) {
            discount = maxDiscount;
        }
        return discount;
    }

    public boolean isUsable() {
        return active && usedCount < usageLimit;
    }
}
