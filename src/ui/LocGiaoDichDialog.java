package ui;

import model.GiaoDich;
import model.NguoiDung;
import model.DanhMuc;
import service.QuanLiChiTieu;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class LocGiaoDichDialog extends JDialog {
    private QuanLiChiTieu service;
    private NguoiDung nguoiDung;
    private DefaultTableModel model;
    private JTextField txtTuNgay, txtDenNgay, txtMin, txtMax, txtGhiChu;
    private JComboBox<String> cboLoai, cboDanhMuc;
    private SimpleDateFormat df = new SimpleDateFormat("dd-MM-yyyy");

    public LocGiaoDichDialog(JFrame parent, NguoiDung nguoiDung, QuanLiChiTieu service, DefaultTableModel model) {
        super(parent, "Lọc giao dịch", true);
        this.service = service;
        this.nguoiDung = nguoiDung;
        this.model = model;

        setSize(400, 300);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        // Panel nhập
        JPanel panelInput = new JPanel(new GridLayout(7, 2, 10, 10));
        panelInput.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panelInput.add(new JLabel("Từ ngày (dd-mm-yyyy):"));
        txtTuNgay = new JTextField();
        panelInput.add(txtTuNgay);

        panelInput.add(new JLabel("Đến ngày (dd-mm-yyyy):"));
        txtDenNgay = new JTextField();
        panelInput.add(txtDenNgay);

        panelInput.add(new JLabel("Loại:"));
        cboLoai = new JComboBox<>(new String[]{"Tất cả", "Chi", "Thu"});
        panelInput.add(cboLoai);

        panelInput.add(new JLabel("Danh mục:"));
        cboDanhMuc = new JComboBox<>();
        panelInput.add(cboDanhMuc);
        
        panelInput.add(new JLabel("Số tiền từ:"));
        txtMin = new JTextField();
        panelInput.add(txtMin);

        panelInput.add(new JLabel("Số tiền đến:"));
        txtMax = new JTextField();
        panelInput.add(txtMax);
        
        panelInput.add(new JLabel("Ghi chú:"));
        txtGhiChu = new JTextField();
        panelInput.add(txtGhiChu);

        add(panelInput, BorderLayout.CENTER);

        // Panel nút
        JPanel panelButtons = new JPanel();
        JButton btnApDung = new JButton("Áp dụng");
        JButton btnHuy = new JButton("Hủy");
        panelButtons.add(btnApDung);
        panelButtons.add(btnHuy);
        add(panelButtons, BorderLayout.SOUTH);

        // ======= Xử lý sự kiện =======
        cboLoai.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                capNhatDanhMucTheoLoai((String) cboLoai.getSelectedItem());
            }
        });

        btnApDung.addActionListener(e -> apDungLoc());
        btnHuy.addActionListener(e -> dispose());

        // Nạp danh mục ban đầu
        capNhatDanhMucTheoLoai("Tất cả");

        setVisible(true);
    }

    // Hàm cập nhật danh mục theo loại được chọn
    private void capNhatDanhMucTheoLoai(String loai) {
        cboDanhMuc.removeAllItems();
        cboDanhMuc.addItem("Tất cả");

        List<DanhMuc> list = new ArrayList<>();
        if (loai.equals("Chi")) {
            list = service.layDanhMucTheoLoai("Chi");
        } else if (loai.equals("Thu")) {
            list = service.layDanhMucTheoLoai("Thu");
        } else {
            // tất cả: gộp cả hai
            list.addAll(service.layDanhMucTheoLoai("Chi"));
            list.addAll(service.layDanhMucTheoLoai("Thu"));
        }

        for (DanhMuc dm : list) {
            cboDanhMuc.addItem(dm.getTen());
        }
    }

    // Hàm áp dụng bộ lọc
    private void apDungLoc() {
        String tuNgayStr = txtTuNgay.getText().trim();
        String denNgayStr = txtDenNgay.getText().trim();
        String loai = (String) cboLoai.getSelectedItem();
        String danhMuc = (String) cboDanhMuc.getSelectedItem();
        String minStr = txtMin.getText().trim();
        String maxStr = txtMax.getText().trim();
        
        Double minVal = null, maxVal = null;
        
        try { if (!minStr.isEmpty()) minVal = Double.parseDouble(minStr); } catch (Exception ignored) {}
        try { if (!maxStr.isEmpty()) maxVal = Double.parseDouble(maxStr); } catch (Exception ignored) {}
        
        String ghiChuFilter = txtGhiChu.getText().trim().toLowerCase();

        Date tuNgay = null, denNgay = null;
        try { if (!tuNgayStr.isEmpty()) tuNgay = df.parse(tuNgayStr); } catch (Exception ignored) {}
        try { if (!denNgayStr.isEmpty()) denNgay = df.parse(denNgayStr); } catch (Exception ignored) {}

        List<GiaoDich> ds = service.layTatCaGiaoDich(nguoiDung.getId());
        model.setRowCount(0);

        for (GiaoDich gd : ds) {
            try {
                Date ngay = df.parse(gd.getNgay());
                if (tuNgay != null && ngay.before(tuNgay)) continue;
                if (denNgay != null && ngay.after(denNgay)) continue;
                if (!loai.equals("Tất cả") && !gd.getLoai().equals(loai)) continue;

                String tenDM = "";
                for (DanhMuc dm : service.layDanhMucTheoLoai(gd.getLoai())) {
                    if (dm.getId() == gd.getCategoryId()) { tenDM = dm.getTen(); break; }
                }
                if (!danhMuc.equals("Tất cả") && !tenDM.equals(danhMuc)) continue;
                
                double soTien = gd.getSoTien();

                if (minVal != null && soTien < minVal) continue;
                if (maxVal != null && soTien > maxVal) continue;
                
                if (!ghiChuFilter.isEmpty()) {
                    if (gd.getGhiChu() == null || !gd.getGhiChu().toLowerCase().contains(ghiChuFilter)) {
                        continue;
                    }
                }

                model.addRow(new Object[]{
                        gd.getId(),
                        gd.getNgay(),
                        gd.getLoai(),
                        tenDM,
                        String.format("%,.0f", gd.getSoTien()),
                        gd.getGhiChu()
                });
            } catch (Exception ignored) {}
        }
        dispose();
    }
}
