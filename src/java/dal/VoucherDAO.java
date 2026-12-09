package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import models.Voucher;

public class VoucherDAO extends DBContext {

    public Voucher findByCode(String code) {
        String sql = "SELECT * FROM VOUCHERS WHERE code = ? AND is_active = 1 " +
                     "AND start_date <= CAST(GETDATE() AS DATE) AND end_date >= CAST(GETDATE() AS DATE)";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, code.trim().toUpperCase());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapVoucher(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean isVoucherUsedByUser(int voucherId, int userId) {
        String sql = "SELECT COUNT(*) FROM VOUCHER_USAGE WHERE voucher_id = ? AND user_id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, voucherId);
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Voucher> getAllVouchers() {
        List<Voucher> list = new ArrayList<>();
        String sql = "SELECT * FROM VOUCHERS ORDER BY created_at DESC";
        try {
            // VOUCHERS doesn't have created_at, use voucher_id
            PreparedStatement ps = connection.prepareStatement(
                "SELECT * FROM VOUCHERS ORDER BY voucher_id DESC");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapVoucher(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Voucher getVoucherById(int voucherId) {
        String sql = "SELECT * FROM VOUCHERS WHERE voucher_id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, voucherId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapVoucher(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean createVoucher(Voucher v) {
        String sql = "INSERT INTO VOUCHERS (code, description, discount_type, discount_value, " +
                     "min_order_value, max_discount, usage_limit, start_date, end_date, is_active) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 1)";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, v.getCode().toUpperCase());
            ps.setString(2, v.getDescription());
            ps.setString(3, v.getDiscountType());
            ps.setBigDecimal(4, v.getDiscountValue());
            ps.setBigDecimal(5, v.getMinOrderValue());
            if (v.getMaxDiscount() != null) ps.setBigDecimal(6, v.getMaxDiscount());
            else ps.setNull(6, java.sql.Types.DECIMAL);
            ps.setInt(7, v.getUsageLimit());
            ps.setString(8, v.getStartDate());
            ps.setString(9, v.getEndDate());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateVoucher(Voucher v) {
        String sql = "UPDATE VOUCHERS SET description=?, discount_type=?, discount_value=?, " +
                     "min_order_value=?, max_discount=?, usage_limit=?, start_date=?, end_date=?, is_active=? " +
                     "WHERE voucher_id=?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, v.getDescription());
            ps.setString(2, v.getDiscountType());
            ps.setBigDecimal(3, v.getDiscountValue());
            ps.setBigDecimal(4, v.getMinOrderValue());
            if (v.getMaxDiscount() != null) ps.setBigDecimal(5, v.getMaxDiscount());
            else ps.setNull(5, java.sql.Types.DECIMAL);
            ps.setInt(6, v.getUsageLimit());
            ps.setString(7, v.getStartDate());
            ps.setString(8, v.getEndDate());
            ps.setBoolean(9, v.isActive());
            ps.setInt(10, v.getVoucherId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean toggleVoucherStatus(int voucherId) {
        String sql = "UPDATE VOUCHERS SET is_active = CASE WHEN is_active = 1 THEN 0 ELSE 1 END WHERE voucher_id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, voucherId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Voucher mapVoucher(ResultSet rs) throws SQLException {
        Voucher v = new Voucher();
        v.setVoucherId(rs.getInt("voucher_id"));
        v.setCode(rs.getString("code"));
        v.setDescription(rs.getString("description"));
        v.setDiscountType(rs.getString("discount_type"));
        v.setDiscountValue(rs.getBigDecimal("discount_value"));
        v.setMinOrderValue(rs.getBigDecimal("min_order_value"));
        v.setMaxDiscount(rs.getBigDecimal("max_discount"));
        v.setUsageLimit(rs.getInt("usage_limit"));
        v.setUsedCount(rs.getInt("used_count"));
        v.setStartDate(rs.getString("start_date"));
        v.setEndDate(rs.getString("end_date"));
        v.setActive(rs.getBoolean("is_active"));
        return v;
    }
}
