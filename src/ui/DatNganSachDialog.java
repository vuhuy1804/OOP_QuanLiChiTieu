package ui;

import dao.BudgetDAO;
import dao.CategoryDAO;
import dao.TransactionDAO;
import model.DanhMuc;
import model.NganSach;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.HashMap;
import java.util.List;

public class DatNganSachDialog extends JDialog {
    private int userId, month, year;
    private JPanel panelMain;
    private BudgetDAO budgetDAO = new BudgetDAO();
    private CategoryDAO catDAO = new CategoryDAO();
    private TransactionDAO txDAO = new TransactionDAO();
    private HashMap<Integer, JTextField> txtFields = new HashMap<>();
    private DecimalFormat df;

    public DatNganSachDialog(JFrame parent, int userId, int month, int year) {
        super(parent, "Đặt ngân sách tháng " + month + "/" + year, true);
        this.userId = userId;
        this.month = month;
        this.year = year;

        // Định dạng tiền có dấu phẩy
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator(',');
        df = new DecimalFormat("#,###");
        df.setDecimalFormatSymbols(symbols);

        setSize(550, 600);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        panelMain = new JPanel(new GridLayout(0, 2, 15, 10));
        panelMain.setBorder(new EmptyBorder(10, 10, 10, 10));
        JScrollPane scroll = new JScrollPane(panelMain);
        add(scroll, BorderLayout.CENTER);

        hienThiDanhSach();

        JButton btnLuu = new JButton("Lưu thay đổi");
        btnLuu.addActionListener(e -> {
            luuNganSach();
            dispose();
        });
        add(btnLuu, BorderLayout.SOUTH);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setVisible(true);
    }

    private void hienThiDanhSach() {
        List<DanhMuc> danhMucs = catDAO.getCategoriesByLoai("Chi");

        for (DanhMuc dm : danhMucs) {
            JPanel left = new JPanel(new BorderLayout());
            left.add(new JLabel(dm.getTen()), BorderLayout.CENTER);

            JTextField txtTien = new JTextField(10);
            txtTien.setHorizontalAlignment(SwingConstants.LEFT);

            Double currentBudget = budgetDAO.getBudget(userId, dm.getId(), month, year);
            if (currentBudget != null && currentBudget > 0)
                txtTien.setText(df.format(currentBudget));

            double chiThucTe = getChiThucTe(dm.getId());
            JLabel lblTrangThai = new JLabel();
            lblTrangThai.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            capNhatTrangThai(lblTrangThai, chiThucTe, currentBudget);

            // Format khi mất focus
            txtTien.addFocusListener(new FocusAdapter() {
                @Override
                public void focusLost(FocusEvent e) {
                    String text = txtTien.getText().replaceAll(",", "").trim();
                    if (text.isEmpty()) {
                        capNhatTrangThai(lblTrangThai, chiThucTe, null);
                        return;
                    }
                    try {
                        double val = Double.parseDouble(text);
                        txtTien.setText(df.format(val)); // format lại sau khi nhập xong
                        capNhatTrangThai(lblTrangThai, chiThucTe, val);
                    } catch (NumberFormatException ex) {
                        txtTien.setText("");
                        capNhatTrangThai(lblTrangThai, chiThucTe, null);
                    }
                }
            });

            JPanel right = new JPanel(new BorderLayout(5, 2));
            right.add(txtTien, BorderLayout.NORTH);
            right.add(lblTrangThai, BorderLayout.CENTER);

            txtFields.put(dm.getId(), txtTien);
            panelMain.add(left);
            panelMain.add(right);
        }
    }

    private void capNhatTrangThai(JLabel lbl, double chiThucTe, Double nganSach) {
        if (nganSach == null || nganSach == 0) {
            lbl.setText("Chưa đặt ngân sách");
            lbl.setForeground(Color.GRAY);
        } else if (chiThucTe > nganSach) {
            double vuot = chiThucTe - nganSach;
            lbl.setText("Đã vượt " + df.format(vuot));
            lbl.setForeground(new Color(220, 20, 60)); // đỏ
        } else {
            lbl.setText("Chi " + df.format(chiThucTe) + " / " + df.format(nganSach));
            lbl.setForeground(new Color(0, 128, 0)); // xanh
        }
    }

    private double getChiThucTe(int categoryId) {
        try {
            String prefix = String.format("%02d-%04d", month, year);
            String sql = "SELECT SUM(so_tien) FROM transactions " +
                    "WHERE user_id=? AND category_id=? AND substr(ngay,4,7)=? AND loai='Chi'";
            try (var conn = dao.DatabaseHelper.getConnection();
                 var ps = conn.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ps.setInt(2, categoryId);
                ps.setString(3, prefix);
                var rs = ps.executeQuery();
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    private void luuNganSach() {
        for (var entry : txtFields.entrySet()) {
            int catId = entry.getKey();
            String val = entry.getValue().getText().replaceAll(",", "").trim();
            if (!val.isEmpty()) {
                try {
                    double tien = Double.parseDouble(val);
                    if (tien > 0) {
                        NganSach ns = new NganSach(0, userId, catId, month, year, tien);
                        budgetDAO.insertOrUpdate(ns);
                    }
                } catch (NumberFormatException ignored) {}
            }
        }
        JOptionPane.showMessageDialog(this, "Đã lưu ngân sách!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }
}
