package ui;

import javax.swing.*;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.List;

public class ChartPanelTheoDanhMuc extends JPanel {
    private List<Object[]> data;
    private static final DecimalFormat moneyFmt = new DecimalFormat("#,###");
    private static final DecimalFormat percentFmt = new DecimalFormat("0.0");

    public ChartPanelTheoDanhMuc() {
        setPreferredSize(new Dimension(300, 400));
    }

    public void updateData(List<Object[]> data) {
        this.data = data;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (data == null || data.isEmpty()) {
            g.drawString("Không có dữ liệu chi tiêu trong tháng này", 20, 20);
            return;
        }

        double total = 0;
        for (Object[] o : data) total += ((Number) o[1]).doubleValue();
        if (total <= 0) {
            g.drawString("Không có dữ liệu chi tiêu trong tháng này", 20, 20);
            return;
        }

        int w = Math.min(getWidth(), getHeight()) - 80;
        int x = (getWidth() - w) / 2;
        int y = 30;
        int diameter = w;

        double start = 0.0;
        int i = 0;

        // Vẽ biểu đồ tròn + phần trăm
        for (Object[] o : data) {
            double val = ((Number) o[1]).doubleValue();
            double angle = val / total * 360.0;

            g.setColor(getColor(i));
            g.fillArc(x, y, diameter, diameter, (int) Math.round(start), (int) Math.round(angle));

            // Hiển thị % trên biểu đồ
            double midAngle = Math.toRadians(start + angle / 2);
            double labelX = x + diameter / 2 + Math.cos(midAngle) * diameter / 3;
            double labelY = y + diameter / 2 - Math.sin(midAngle) * diameter / 3;
            String percentText = percentFmt.format(val / total * 100) + "%";
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 12));
            g.drawString(percentText, (int) labelX - 10, (int) labelY);

            start += angle;
            i++;
        }

        // Vẽ legend (tên + giá trị + %)
        int lx = 30;
        int ly = y + diameter + 40;
        i = 0;
        for (Object[] o : data) {
            g.setColor(getColor(i));
            g.fillRect(lx, ly + i * 22, 16, 16);
            g.setColor(Color.BLACK);
            String name = (String) o[0];
            double val = ((Number) o[1]).doubleValue();
            double percent = val / total * 100.0;
            String valFormatted = moneyFmt.format(val);
            String label = String.format("%s (%s - %s%%)", name, valFormatted, percentFmt.format(percent));
            g.drawString(label, lx + 22, ly + 12 + i * 22);
            i++;
        }
    }

    private Color getColor(int i) {
        Color[] cs = new Color[]{
                new Color(0x4E79A7), new Color(0xF28E2B), new Color(0xE15759),
                new Color(0x76B7B2), new Color(0x59A14F), new Color(0xEDC948),
                new Color(0xB07AA1), new Color(0xFF9DA7)
        };
        return cs[i % cs.length];
    }
}
