package dao;

import model.DanhMuc;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {
    public List<DanhMuc> getCategoriesByLoai(String loai) {
        List<DanhMuc> ds = new ArrayList<>();
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT id, ten, loai FROM categories WHERE loai = ?")) {
            ps.setString(1, loai);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ds.add(new DanhMuc(rs.getInt("id"), rs.getString("ten"), rs.getString("loai")));
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ds;
    }

    public DanhMuc getById(int id) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT id, ten, loai FROM categories WHERE id = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                DanhMuc dm = new DanhMuc(rs.getInt("id"), rs.getString("ten"), rs.getString("loai"));
                rs.close();
                return dm;
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
