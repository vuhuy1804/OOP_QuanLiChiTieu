package dao;

import model.NganSach;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BudgetDAO {
    public boolean insertOrUpdate(NganSach ns) {
        String sqlCheck = "SELECT id FROM budgets WHERE user_id=? AND category_id=? AND month=? AND year=?";
        String sqlInsert = "INSERT INTO budgets(user_id, category_id, month, year, amount) VALUES(?,?,?,?,?)";
        String sqlUpdate = "UPDATE budgets SET amount=? WHERE id=?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement psCheck = conn.prepareStatement(sqlCheck)) {
            psCheck.setInt(1, ns.getUserId());
            psCheck.setInt(2, ns.getCategoryId());
            psCheck.setInt(3, ns.getMonth());
            psCheck.setInt(4, ns.getYear());
            ResultSet rs = psCheck.executeQuery();
            if (rs.next()) {
                int id = rs.getInt("id");
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                    ps.setDouble(1, ns.getAmount());
                    ps.setInt(2, id);
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                    ps.setInt(1, ns.getUserId());
                    ps.setInt(2, ns.getCategoryId());
                    ps.setInt(3, ns.getMonth());
                    ps.setInt(4, ns.getYear());
                    ps.setDouble(5, ns.getAmount());
                    ps.executeUpdate();
                }
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Double getBudget(int userId, int categoryId, int month, int year) {
        String sql = "SELECT amount FROM budgets WHERE user_id=? AND category_id=? AND month=? AND year=?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, categoryId);
            ps.setInt(3, month);
            ps.setInt(4, year);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble("amount");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public List<NganSach> getAllBudgets(int userId, int month, int year) {
        List<NganSach> list = new ArrayList<>();
        String sql = "SELECT * FROM budgets WHERE user_id=? AND month=? AND year=?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, month);
            ps.setInt(3, year);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                NganSach ns = new NganSach(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    rs.getInt("category_id"),
                    rs.getInt("month"),
                    rs.getInt("year"),
                    rs.getDouble("amount")
                );
                list.add(ns);
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
