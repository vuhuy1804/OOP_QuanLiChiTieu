package dao;

import java.sql.*;

public class DatabaseHelper {
    private static final String URL = "jdbc:sqlite:expense_manager.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void initDatabase() {
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            // Bảng users
            st.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "ten_nguoi_dung TEXT," +
                    "tai_khoan TEXT UNIQUE," +
                    "mat_khau TEXT" +
                    ")");
            // Bảng categories
            st.execute("CREATE TABLE IF NOT EXISTS categories (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "ten TEXT," +
                    "loai TEXT" + // "Expense" hoặc "Income"
                    ")");
            // Bảng transactions
            st.execute("CREATE TABLE IF NOT EXISTS transactions (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "user_id INTEGER," +
                    "category_id INTEGER," +
                    "loai TEXT," + // "Chi" hoặc "Thu"
                    "so_tien REAL," +
                    "ngay TEXT," + // dd-MM-yyyy
                    "ghi_chu TEXT" +
                    ")");
            
            // Bảng budgets (ngân sách hàng tháng)
            st.execute("CREATE TABLE IF NOT EXISTS budgets (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "user_id INTEGER NOT NULL," +
                    "category_id INTEGER NOT NULL," +
                    "month INTEGER NOT NULL," +
                    "year INTEGER NOT NULL," +
                    "amount REAL NOT NULL," +
                    "FOREIGN KEY (user_id) REFERENCES users(id)," +
                    "FOREIGN KEY (category_id) REFERENCES categories(id)" +
                    ")");

            // Thêm danh mục mặc định (nếu chưa có)
            // Loại "Chi": Chi tiêu - Sinh hoạt, Chi phí phát sinh, Chi phí cố định, Đầu tư - Tiết kiệm, Cho vay, Trả nợ
            // Loại "Thu": Lương, Thưởng, Trợ cấp, Kinh doanh ngoài, Lợi nhuận, Thu hồi nợ, Tiền vay
            String[] danhMucChi = {
                "Chi tiêu - Sinh hoạt",
                "Chi phí phát sinh",
                "Chi phí cố định",
                "Đầu tư - Tiết kiệm",
                "Cho vay",
                "Trả nợ"
            };
            String[] danhMucThu = {
                "Lương",
                "Thưởng",
                "Trợ cấp",
                "Kinh doanh ngoài",
                "Lợi nhuận",
                "Thu hồi nợ",
                "Tiền vay"
            };


            // Kiểm tra và insert nếu cần
            PreparedStatement psCheck = conn.prepareStatement("SELECT COUNT(*) FROM categories");
            ResultSet rs = psCheck.executeQuery();
            int count = 0;
            if (rs.next()) count = rs.getInt(1);
            rs.close();
            psCheck.close();

            if (count == 0) {
                PreparedStatement psIns = conn.prepareStatement("INSERT INTO categories(ten, loai) VALUES(?, ?)");
                for (String s : danhMucChi) {
                    psIns.setString(1, s);
                    psIns.setString(2, "Chi");
                    psIns.executeUpdate();
                }
                for (String s : danhMucThu) {
                    psIns.setString(1, s);
                    psIns.setString(2, "Thu");
                    psIns.executeUpdate();
                }
                psIns.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
