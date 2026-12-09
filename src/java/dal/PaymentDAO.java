package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import models.Payment;

public class PaymentDAO extends DBContext {

    /**
     * Lưu thông tin giao dịch thanh toán (Mock/Sandbox)
     */
    public boolean createPayment(Payment p) {
        String sql = "INSERT INTO PAYMENTS (booking_id, txn_ref, transaction_no, amount, " +
                     "payment_method, payment_status, bank_code, notes) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, p.getBookingId());
            ps.setString(2, p.getTxnRef());
            ps.setString(3, p.getTransactionNo());
            ps.setBigDecimal(4, p.getAmount());
            ps.setString(5, p.getPaymentMethod() != null ? p.getPaymentMethod() : "MOCK_PAYMENT");
            ps.setString(6, p.getPaymentStatus());
            ps.setString(7, p.getBankCode());
            ps.setString(8, p.getNotes());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public Payment getPaymentByBookingId(int bookingId) {
        String sql = "SELECT p.*, b.booking_code FROM PAYMENTS p " +
                     "JOIN BOOKINGS b ON p.booking_id = b.booking_id " +
                     "WHERE p.booking_id = ? ORDER BY p.payment_id DESC";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapPayment(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Payment getPaymentByTxnRef(String txnRef) {
        String sql = "SELECT p.*, b.booking_code FROM PAYMENTS p " +
                     "JOIN BOOKINGS b ON p.booking_id = b.booking_id " +
                     "WHERE p.txn_ref = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, txnRef);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapPayment(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private Payment mapPayment(ResultSet rs) throws SQLException {
        Payment p = new Payment();
        p.setPaymentId(rs.getInt("payment_id"));
        p.setBookingId(rs.getInt("booking_id"));
        p.setTxnRef(rs.getString("txn_ref"));
        p.setTransactionNo(rs.getString("transaction_no"));
        p.setAmount(rs.getBigDecimal("amount"));
        p.setPaymentMethod(rs.getString("payment_method"));
        p.setPaymentStatus(rs.getString("payment_status"));
        p.setPaymentTime(rs.getTimestamp("payment_time"));
        p.setResponseCode(rs.getString("response_code"));
        p.setBankCode(rs.getString("bank_code"));
        p.setNotes(rs.getString("notes"));
        try { p.setBookingCode(rs.getString("booking_code")); } catch (SQLException ignored) {}
        return p;
    }
}
