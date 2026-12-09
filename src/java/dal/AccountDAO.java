package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import models.Account;

public class AccountDAO extends DBContext {

    public Account checkLogin(String email, String password) {
        String sql = "SELECT * FROM USERS WHERE email = ? AND password_hash = ? AND is_active = 1";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapAccount(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean emailExists(String email) {
        String sql = "SELECT COUNT(*) FROM USERS WHERE email = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean register(String fullName, String email, String phone, String password) {
        String sql = "INSERT INTO USERS (full_name, email, phone, password_hash, role) VALUES (?, ?, ?, ?, 'CUSTOMER')";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, password);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean register(Account acc) {
        if (acc == null) return false;
        return register(acc.getFullName(), acc.getEmail(), acc.getPhone(), acc.getPassword());
    }

    public Account getAccountById(int userId) {
        String sql = "SELECT * FROM USERS WHERE user_id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapAccount(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Account> getAllAccounts() {
        List<Account> list = new ArrayList<>();
        String sql = "SELECT * FROM USERS ORDER BY created_at DESC";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapAccount(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Account> getAccountsByRole(String role) {
        List<Account> list = new ArrayList<>();
        String sql = "SELECT * FROM USERS WHERE role = ? AND is_active = 1 ORDER BY full_name";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, role);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapAccount(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean createAccount(String fullName, String email, String phone, String password, String role) {
        String sql = "INSERT INTO USERS (full_name, email, phone, password_hash, role) VALUES (?, ?, ?, ?, ?)";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, password);
            ps.setString(5, role);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateAccount(int userId, String fullName, String phone, String role, boolean isActive) {
        String sql = "UPDATE USERS SET full_name = ?, phone = ?, role = ?, is_active = ? WHERE user_id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, fullName);
            ps.setString(2, phone);
            ps.setString(3, role);
            ps.setBoolean(4, isActive);
            ps.setInt(5, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateProfile(int userId, String fullName, String phone, String address) {
        String sql = "UPDATE USERS SET full_name = ?, phone = ?, address = ? WHERE user_id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, fullName);
            ps.setString(2, phone);
            ps.setString(3, address);
            ps.setInt(4, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        String checkSql = "SELECT COUNT(*) FROM USERS WHERE user_id = ? AND password_hash = ?";
        String updateSql = "UPDATE USERS SET password_hash = ? WHERE user_id = ?";
        try {
            PreparedStatement checkPs = connection.prepareStatement(checkSql);
            checkPs.setInt(1, userId);
            checkPs.setString(2, oldPassword);
            ResultSet rs = checkPs.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                PreparedStatement updatePs = connection.prepareStatement(updateSql);
                updatePs.setString(1, newPassword);
                updatePs.setInt(2, userId);
                return updatePs.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean toggleStatus(int userId) {
        String sql = "UPDATE USERS SET is_active = CASE WHEN is_active = 1 THEN 0 ELSE 1 END WHERE user_id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int countByRole(String role) {
        String sql = "SELECT COUNT(*) FROM USERS WHERE role = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, role);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Account mapAccount(ResultSet rs) throws SQLException {
        Account acc = new Account();
        acc.setAccountId(rs.getInt("user_id"));
        acc.setFullName(rs.getString("full_name"));
        acc.setEmail(rs.getString("email"));
        acc.setPhone(rs.getString("phone"));
        acc.setPassword(rs.getString("password_hash"));
        acc.setRole(rs.getString("role"));
        acc.setActive(rs.getBoolean("is_active"));
        acc.setAvatar(rs.getString("avatar"));
        acc.setAddress(rs.getString("address"));
        return acc;
    }
}
