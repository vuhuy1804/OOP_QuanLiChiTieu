package ui;

import model.DanhMuc;
import model.GiaoDich;
import model.NguoiDung;
import service.QuanLiChiTieu;

import javax.swing.*;
import java.awt.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class FormGiaoDichDialog extends JDialog {
    private QuanLiChiTieu service = new QuanLiChiTieu();
    private NguoiDung user;
    private GiaoDich giaoDich; // null = thêm mới

    public FormGiaoDichDialog(JFrame parent, NguoiDung user) {
        this(parent, user, null);
    }

    public FormGiaoDichDialog(JFrame parent, NguoiDung user, GiaoDich giaoDich) {
        super(parent, giaoDich == null ? "Ghi chép giao dịch" : "Chi tiết giao dịch", true);
        this.user = user;
        this.giaoDich = giaoDich;
        setSize(460, 420);
        setLocationRelativeTo(parent);
        setLayout(new GridBagLayout());

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);

        JLabel lblLoai = new JLabel("Loại:");
        JComboBox<String> cbLoai = new JComboBox<>(new String[]{"Chi", "Thu"});
        c.gridx = 0; c.gridy = 0; add(lblLoai, c);
        c.gridx = 1; add(cbLoai, c);

        JLabel lblSoTien = new JLabel("Số tiền:");
        JTextField txtSoTien = new JTextField(15);
        c.gridx = 0; c.gridy = 1; add(lblSoTien, c);
        c.gridx = 1; add(txtSoTien, c);

        JLabel lblDanhMuc = new JLabel("Danh mục:");
        JComboBox<DanhMuc> cbDanhMuc = new JComboBox<>();
        c.gridx = 0; c.gridy = 2; add(lblDanhMuc, c);
        c.gridx = 1; add(cbDanhMuc, c);

        JLabel lblNgay = new JLabel("Ngày (dd-mm-yyyy):");
        JTextField txtNgay = new JTextField(15);
        c.gridx = 0; c.gridy = 3; add(lblNgay, c);
        c.gridx = 1; add(txtNgay, c);

        JLabel lblGhiChu = new JLabel("Ghi chú:");
        JTextArea txtGhiChu = new JTextArea(4, 15);
        c.gridx = 0; c.gridy = 4; add(lblGhiChu, c);
        c.gridx = 1; add(new JScrollPane(txtGhiChu), c);

        // ==== Tạo formatter cho số tiền ====
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator(',');
        DecimalFormat df = new DecimalFormat("#,###");
        df.setDecimalFormatSymbols(symbols);
        df.setMaximumFractionDigits(0);

        // Nhóm nút
        JButton btnLuu = new JButton("Thêm giao dịch");
        JButton btnSua = new JButton("Sửa giao dịch");
        JButton btnXoa = new JButton("Xóa giao dịch");
        JButton btnHuy = new JButton("Đóng");

        JPanel pBtn = new JPanel();
        c.gridx = 0; c.gridy = 5; c.gridwidth = 2;
        add(pBtn, c);

        // load danh mục ban đầu
        loadDanhMuc(cbDanhMuc, "Chi");

        cbLoai.addActionListener(e -> {
            String loai = (String) cbLoai.getSelectedItem();
            loadDanhMuc(cbDanhMuc, loai);
        });

        // Nếu là chế độ sửa
        if (giaoDich != null) {
            cbLoai.setSelectedItem(giaoDich.getLoai());
            txtSoTien.setText(df.format(giaoDich.getSoTien())); // ✅ format có dấu phẩy
            txtNgay.setText(giaoDich.getNgay());
            txtGhiChu.setText(giaoDich.getGhiChu());
            loadDanhMuc(cbDanhMuc, giaoDich.getLoai());
            // chọn danh mục phù hợp
            for (int i = 0; i < cbDanhMuc.getItemCount(); i++) {
                if (cbDanhMuc.getItemAt(i).getId() == giaoDich.getCategoryId()) {
                    cbDanhMuc.setSelectedIndex(i);
                    break;
                }
            }

            pBtn.add(btnSua);
            pBtn.add(btnXoa);
            pBtn.add(btnHuy);
        } else {
            pBtn.add(btnLuu);
            pBtn.add(btnHuy);
        }

        // ==== XỬ LÝ SỰ KIỆN ====
        btnLuu.addActionListener(e -> {
            String loai = (String) cbLoai.getSelectedItem();
            DanhMuc dm = (DanhMuc) cbDanhMuc.getSelectedItem();
            String soTienS = txtSoTien.getText().trim().replaceAll(",", ""); // ✅ loại bỏ dấu phẩy
            String ngay = txtNgay.getText().trim();
            String ghiChu = txtGhiChu.getText().trim();

            if (soTienS.isEmpty() || dm == null || ngay.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đủ thông tin.");
                return;
            }
            double soTien;
            try { soTien = Double.parseDouble(soTienS); }
            catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Số tiền không hợp lệ."); return;
            }

            GiaoDich gd = new GiaoDich(0, user.getId(), dm.getId(), loai, soTien, ngay, ghiChu);
            if (service.themGiaoDich(gd)) {
                JOptionPane.showMessageDialog(this, "Thêm giao dịch thành công!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Lỗi khi thêm giao dịch!");
            }
        });

        btnSua.addActionListener(e -> {
            String loai = (String) cbLoai.getSelectedItem();
            DanhMuc dm = (DanhMuc) cbDanhMuc.getSelectedItem();
            String soTienS = txtSoTien.getText().trim().replaceAll(",", ""); // ✅ loại bỏ dấu phẩy
            String ngay = txtNgay.getText().trim();
            String ghiChu = txtGhiChu.getText().trim();

            double soTien;
            try { soTien = Double.parseDouble(soTienS); }
            catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Số tiền không hợp lệ!"); return; }

            GiaoDich gd = new GiaoDich(giaoDich.getId(), user.getId(), dm.getId(), loai, soTien, ngay, ghiChu);
            boolean ok = service.suaGiaoDich(gd);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Cập nhật giao dịch thành công!");
                dispose();
            } else JOptionPane.showMessageDialog(this, "Lỗi khi cập nhật!");
        });

        btnXoa.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa giao dịch này?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                boolean ok = service.xoaGiaoDich(giaoDich.getId());
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Đã xóa giao dịch!");
                    dispose();
                } else JOptionPane.showMessageDialog(this, "Lỗi khi xóa!");
            }
        });

        btnHuy.addActionListener(e -> dispose());

        // ngày mặc định nếu là thêm mới
        if (giaoDich == null) {
            txtNgay.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        }

        setVisible(true);
    }

    private void loadDanhMuc(JComboBox<DanhMuc> cb, String loai) {
        cb.removeAllItems();
        List<DanhMuc> ds = service.layDanhMucTheoLoai(loai);
        for (DanhMuc d : ds) cb.addItem(d);
    }
}
