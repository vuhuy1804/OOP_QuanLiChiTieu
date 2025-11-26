package dao;

import model.GiaoDich;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {
    public boolean insert(GiaoDich gd) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO transactions(user_id, category_id, loai, so_tien, ngay, ghi_chu) VALUES(?,?,?,?,?,?)")) {
            ps.setInt(1, gd.getUserId());
            ps.setInt(2, gd.getCategoryId());
            ps.setString(3, gd.getLoai());
            ps.setDouble(4, gd.getSoTien());
            ps.setString(5, gd.getNgay());
            ps.setString(6, gd.getGhiChu());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public GiaoDich getById(int id) {
        String sql = "SELECT * FROM transactions WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new GiaoDich(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getInt("category_id"),
                        rs.getString("loai"),
                        rs.getDouble("so_tien"),
                        rs.getString("ngay"),
                        rs.getString("ghi_chu")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateTransaction(GiaoDich gd) {
        String sql = "UPDATE transactions SET category_id=?, loai=?, so_tien=?, ngay=?, ghi_chu=? WHERE id=?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gd.getCategoryId());
            ps.setString(2, gd.getLoai());
            ps.setDouble(3, gd.getSoTien());
            ps.setString(4, gd.getNgay());
            ps.setString(5, gd.getGhiChu());
            ps.setInt(6, gd.getId());
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteTransaction(int id) {
        String sql = "DELETE FROM transactions WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public List<GiaoDich> getByUserAndMonth(int userId, int year, int month) {
        List<GiaoDich> ds = new ArrayList<>();
        // ngày có dạng dd-MM-yyyy, lọc theo MM-yyyy
        String prefix = String.format("%02d-%04d", month, year);
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id, user_id, category_id, loai, so_tien, ngay, ghi_chu " +
                             "FROM transactions " +
                             "WHERE user_id = ? AND substr(ngay,4,7) = ? " +
                             "ORDER BY ngay DESC")) {
            ps.setInt(1, userId);
            ps.setString(2, prefix);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ds.add(new GiaoDich(rs.getInt("id"), rs.getInt("user_id"), rs.getInt("category_id"),
                        rs.getString("loai"), rs.getDouble("so_tien"), rs.getString("ngay"), rs.getString("ghi_chu")));
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ds;
    }

    public double getTotalByUserMonthAndLoai(int userId, int year, int month, String loai) {
        String prefix = String.format("%02d-%04d", month, year);
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT SUM(so_tien) FROM transactions " +
                             "WHERE user_id = ? AND substr(ngay,4,7) = ? AND loai = ?")) {
            ps.setInt(1, userId);
            ps.setString(2, prefix);
            ps.setString(3, loai);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                double v = rs.getDouble(1);
                rs.close();
                return v;
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }
    
    public double getTotalByCategory(int userId, int categoryId, int year, int month) {
        String prefix = String.format("%02d-%04d", month, year);
        String sql = "SELECT SUM(so_tien) FROM transactions WHERE user_id=? AND category_id=? AND substr(ngay,4,7)=? AND loai='Chi'";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, categoryId);
            ps.setString(3, prefix);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<Object[]> getSumByCategoryForMonth(int userId, int year, int month) {
        List<Object[]> res = new ArrayList<>();
        String prefix = String.format("%02d-%04d", month, year);
        String sql = "SELECT c.ten, SUM(t.so_tien) as tong FROM transactions t " +
                "JOIN categories c ON t.category_id = c.id " +
                "WHERE t.user_id = ? AND substr(t.ngay,4,7) = ? AND t.loai = 'Chi' " +
                "GROUP BY c.ten ORDER BY tong DESC";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, prefix);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                res.add(new Object[]{ rs.getString("ten"), rs.getDouble("tong") });
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }
    
    public List<GiaoDich> getAllByUser(int userId) {
        List<GiaoDich> ds = new ArrayList<>();
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM transactions WHERE user_id = ? ORDER BY ngay DESC")) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ds.add(new GiaoDich(
                        rs.getInt("id"), rs.getInt("user_id"), rs.getInt("category_id"),
                        rs.getString("loai"), rs.getDouble("so_tien"),
                        rs.getString("ngay"), rs.getString("ghi_chu")
                ));
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ds;
    }
}
