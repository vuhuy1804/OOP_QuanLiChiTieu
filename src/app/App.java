package app;

import dao.DatabaseHelper;
import model.NguoiDung;
import service.QuanLiChiTieu;
import ui.DangNhapFrame;
import ui.MainFrame;
import utils.SessionManager;

public class App {
    public static void main(String[] args) {
        DatabaseHelper.initDatabase(); // tạo DB + bảng + danh mục mặc định

        javax.swing.SwingUtilities.invokeLater(() -> {
            QuanLiChiTieu service = new QuanLiChiTieu();
            Integer savedUserId = SessionManager.getSavedSession();

            if (savedUserId != null) {
                NguoiDung user = service.getNguoiDungById(savedUserId);
                if (user != null) {
                    new MainFrame(user); // Mở thẳng vào giao diện chính
                    return;
                }
            }

            new DangNhapFrame(); // Nếu chưa có session thì đăng nhập bình thường
        });
    }
}
