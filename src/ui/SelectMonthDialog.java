package ui;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class SelectMonthDialog extends JDialog {
    private JComboBox<Integer> cbMonth;
    private JComboBox<Integer> cbYear;
    private boolean confirmed = false;

    public SelectMonthDialog(JFrame parent) {
        super(parent, "Chọn tháng để xuất báo cáo", true);

        LocalDate now = LocalDate.now();

        cbMonth = new JComboBox<>();
        for (int i = 1; i <= 12; i++) cbMonth.addItem(i);
        cbMonth.setSelectedItem(now.getMonthValue());

        cbYear = new JComboBox<>();
        for (int y = now.getYear() - 5; y <= now.getYear() + 1; y++) cbYear.addItem(y);
        cbYear.setSelectedItem(now.getYear());

        JButton btnExport = new JButton("Xuất báo cáo");
        JButton btnCancel = new JButton("Hủy");

        btnExport.addActionListener(e -> {
            confirmed = true;
            dispose();
        });

        btnCancel.addActionListener(e -> dispose());

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.add(new JLabel("Tháng:"));
        panel.add(cbMonth);
        panel.add(new JLabel("Năm:"));
        panel.add(cbYear);
        panel.add(btnExport);
        panel.add(btnCancel);

        add(panel);
        pack();
        setLocationRelativeTo(parent);
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public int getSelectedMonth() {
        return (int) cbMonth.getSelectedItem();
    }

    public int getSelectedYear() {
        return (int) cbYear.getSelectedItem();
    }
}
