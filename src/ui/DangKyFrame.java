package ui;

import service.QuanLiChiTieu;

import javax.swing.*;
import java.awt.*;

public class DangKyFrame extends JFrame {
    private QuanLiChiTieu service = new QuanLiChiTieu();
    private JFrame parent;

    public DangKyFrame(JFrame parent) {
        this.parent = parent;
        setTitle("Đăng ký tài khoản");
        setSize(420, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8,8,8,8);

        c.gridx = 0; c.gridy = 0; p.add(new JLabel("Tên người dùng:"), c);
        JTextField txtTen = new JTextField(18);
        c.gridx = 1; p.add(txtTen, c);

        c.gridx = 0; c.gridy = 1; p.add(new JLabel("Tài khoản:"), c);
        JTextField txtTk = new JTextField(18);
        c.gridx = 1; p.add(txtTk, c);

        c.gridx = 0; c.gridy = 2; p.add(new JLabel("Mật khẩu:"), c);
        JPasswordField txtMk = new JPasswordField(18);
        c.gridx = 1; p.add(txtMk, c);
        
        c.gridx = 0; c.gridy = 3; p.add(new JLabel("Xác nhận mật khẩu:"), c);
        JPasswordField txtMk2 = new JPasswordField(18);
        c.gridx = 1; p.add(txtMk2, c);

        JButton btnDangKy = new JButton("Đăng ký");
        JButton btnHuy = new JButton("Hủy");
        JPanel pBtn = new JPanel(); pBtn.add(btnDangKy); pBtn.add(btnHuy);
        c.gridx = 0; c.gridy = 4; 
        c.gridwidth = 2; 
        p.add(pBtn, c);

        add(p);

        btnDangKy.addActionListener(e -> {
            String ten = txtTen.getText().trim();
            String tk = txtTk.getText().trim();
            String mk = new String(txtMk.getPassword());
            String mk2 = new String(txtMk2.getPassword());
            if (ten.isEmpty() || tk.isEmpty() || mk.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng điền đầy đủ thông tin");
                return;
            }
            if (!mk.equals(mk2)) {
                JOptionPane.showMessageDialog(this, "Mật khẩu xác nhận không khớp");
                return;
            }
            boolean ok = service.dangKy(ten, tk, mk);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Đăng ký thành công. Vui lòng đăng nhập.");
                this.dispose();
                parent.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Đăng ký thất bại. Tài khoản có thể đã tồn tại.");
            }
        });

        btnHuy.addActionListener(e -> {
            this.dispose();
            parent.setVisible(true);
        });

        setVisible(true);
    }
}
