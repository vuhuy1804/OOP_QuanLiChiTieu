package ui;

import model.NguoiDung;
import service.QuanLiChiTieu;

import javax.swing.*;
import java.awt.*;

public class DangNhapFrame extends JFrame {
    private QuanLiChiTieu service = new QuanLiChiTieu();

    public DangNhapFrame() {
        setTitle("Đăng nhập - Ứng dụng quản lý chi tiêu");
        setSize(400, 250);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8,8,8,8);
        c.gridx = 0; c.gridy = 0; p.add(new JLabel("Tài khoản:"), c);
        JTextField txtTaiKhoan = new JTextField(18);
        c.gridx = 1; p.add(txtTaiKhoan, c);

        c.gridx = 0; c.gridy = 1; p.add(new JLabel("Mật khẩu:"), c);
        JPasswordField txtMatKhau = new JPasswordField(18);
        c.gridx = 1; p.add(txtMatKhau, c);

        JButton btnDangNhap = new JButton("Đăng nhập");
        JButton btnDangKy = new JButton("Đăng ký");
        JPanel pBtn = new JPanel();
        pBtn.add(btnDangNhap); pBtn.add(btnDangKy);
        c.gridx = 0; c.gridy = 2; c.gridwidth = 2; p.add(pBtn, c);

        add(p);

        btnDangKy.addActionListener(e -> {
            new DangKyFrame(this);
            setVisible(false);
        });

        btnDangNhap.addActionListener(e -> {
            String tk = txtTaiKhoan.getText().trim();
            String mk = new String(txtMatKhau.getPassword());
            if (tk.isEmpty() || mk.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập tài khoản và mật khẩu");
                return;
            }
            NguoiDung u = service.dangNhap(tk, mk);
            if (u != null) {
                utils.SessionManager.saveSession(u.getId()); // Lưu phiên đăng nhập
                JOptionPane.showMessageDialog(this, "Đăng nhập thành công");
                // Mở MainFrame
                new MainFrame(u);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Đăng nhập thất bại. Kiểm tra tài khoản/mật khẩu");
            }
        });

        setVisible(true);
    }
}
