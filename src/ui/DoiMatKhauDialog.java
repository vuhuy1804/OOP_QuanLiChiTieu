package ui;

import java.awt.Frame;
import javax.swing.*;
import dao.UserDAO;
import model.NguoiDung;

public class DoiMatKhauDialog extends JDialog {

    private final NguoiDung user;
    private JPasswordField txtMatKhauHienTai;
    private JPasswordField txtMatKhauMoi;
    private JPasswordField txtXacNhanMatKhauMoi;
    private JButton btnLuu;
    private JButton btnHuy;

    public DoiMatKhauDialog(Frame parent, boolean modal, NguoiDung user) {
        super(parent, modal);
        this.user = user;
        initComponents();
    }

    private void initComponents() {
        setTitle("Đổi mật khẩu");

        JLabel lblMKCu = new JLabel("Mật khẩu hiện tại:");
        JLabel lblMKMoi = new JLabel("Mật khẩu mới:");
        JLabel lblXNMoi = new JLabel("Xác nhận mật khẩu mới:");

        txtMatKhauHienTai = new JPasswordField(20);
        txtMatKhauMoi = new JPasswordField(20);
        txtXacNhanMatKhauMoi = new JPasswordField(20);

        btnLuu = new JButton("Lưu");
        btnHuy = new JButton("Hủy");

        btnLuu.addActionListener(e -> doiMatKhau());
        btnHuy.addActionListener(e -> dispose());

        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setLayout(new java.awt.GridLayout(4, 2, 5, 5));

        panel.add(lblMKCu);
        panel.add(txtMatKhauHienTai);
        panel.add(lblMKMoi);
        panel.add(txtMatKhauMoi);
        panel.add(lblXNMoi);
        panel.add(txtXacNhanMatKhauMoi);
        
        JPanel pBtn = new JPanel();
        pBtn.add(btnLuu); pBtn.add(btnHuy);
        
        panel.add(new JLabel()); panel.add(pBtn);

        setContentPane(panel);
        pack();
    }

    private void doiMatKhau() {
        String mkCu = new String(txtMatKhauHienTai.getPassword());
        String mkMoi = new String(txtMatKhauMoi.getPassword());
        String xnMoi = new String(txtXacNhanMatKhauMoi.getPassword());

        if (mkCu.isEmpty() || mkMoi.isEmpty() || xnMoi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        // kiểm tra mật khẩu hiện tại
        if (!mkCu.equals(user.getMatKhau())) {
            JOptionPane.showMessageDialog(this, "Mật khẩu hiện tại không chính xác!");
            return;
        }

        if (!mkMoi.equals(xnMoi)) {
            JOptionPane.showMessageDialog(this, "Xác nhận mật khẩu mới không khớp!");
            return;
        }

        UserDAO dao = new UserDAO();
        boolean ok = dao.updatePassword(user.getId(), mkMoi);
        if (ok) {
            user.setMatKhau(mkMoi); // cập nhật user đang đăng nhập
            JOptionPane.showMessageDialog(this, "Đổi mật khẩu thành công!");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Không thể cập nhật mật khẩu!");
        }
    }
}
