package dao;

import model.NguoiDung;
import java.sql.*;

public class UserDAO {
    public boolean taiKhoanTonTai(String taiKhoan) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT id FROM users WHERE tai_khoan = ?")) {
            ps.setString(1, taiKhoan);
            ResultSet rs = ps.executeQuery();
            boolean ok = rs.next();
            rs.close();
            return ok;
        } catch (SQLException e) {
            e.printStackTrace();
            return true;
        }
    }

    public boolean dangKy(String ten, String tk, String mk) {
        if (taiKhoanTonTai(tk)) return false;
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO users(ten_nguoi_dung, tai_khoan, mat_khau) VALUES(?,?,?)")) {
            ps.setString(1, ten);
            ps.setString(2, tk);
            ps.setString(3, mk); // Lưu thẳng cho đơn giản (khóa học). Nên hash trong thực tế.
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public NguoiDung dangNhap(String taiKhoan, String matKhau) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT id, ten_nguoi_dung, tai_khoan, mat_khau FROM users WHERE tai_khoan = ? AND mat_khau = ?")) {
            ps.setString(1, taiKhoan);
            ps.setString(2, matKhau);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                NguoiDung u = new NguoiDung(rs.getInt("id"), rs.getString("ten_nguoi_dung"), rs.getString("tai_khoan"), rs.getString("mat_khau"));
                rs.close();
                return u;
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public NguoiDung getById(int id) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id, ten_nguoi_dung, tai_khoan, mat_khau FROM users WHERE id = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                NguoiDung u = new NguoiDung(
                    rs.getInt("id"),
                    rs.getString("ten_nguoi_dung"),
                    rs.getString("tai_khoan"),
                    rs.getString("mat_khau")
                );
                rs.close();
                return u;
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public boolean updatePassword(int userId, String newPassword) {
        String sql = "UPDATE users SET mat_khau = ? WHERE id = ?";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newPassword);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
