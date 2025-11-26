package ui;

import model.*;
import service.QuanLiChiTieu;
import dao.*;
import ui.SelectMonthDialog;

import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.Font;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.text.DecimalFormat;
import java.io.*;

// Workbook + Sheet + Row + Cell
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

// Drawing & Chart (XDDF – dùng cho POI 5.x)
import org.apache.poi.xddf.usermodel.*;
import org.apache.poi.xddf.usermodel.chart.*;
import org.apache.poi.xssf.usermodel.XSSFChart;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFDrawing;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;


public class MainFrame extends JFrame {
    private QuanLiChiTieu service = new QuanLiChiTieu();
    private NguoiDung user;
    private int year, month; // tháng đang xem
    private JLabel lblXinChao, lblTongThu, lblTongChi, lblSoDu;
    private DefaultTableModel tableModel;
    private JTable table;
    private ChartPanelTheoDanhMuc chartPanel;

    public MainFrame(NguoiDung user) {
        this.user = user;
        LocalDate today = LocalDate.now();
        year = today.getYear();
        month = today.getMonthValue();

        setTitle("Quản lý chi tiêu - " + user.getTenNguoiDung());
        setSize(900, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8,8));

        // ======= Thanh trên cùng: Xin chào + Tiện ích =======
        JPanel top = new JPanel(new BorderLayout());
        lblXinChao = new JLabel("Xin chào, " + user.getTenNguoiDung());
        lblXinChao.setFont(new Font("SansSerif", Font.BOLD, 16));
        top.add(lblXinChao, BorderLayout.WEST);

        JToolBar toolBar = new JToolBar();
        JButton btnLoc = new JButton("🔍 Lọc");
        JButton btnBoLoc = new JButton("♻️ Bỏ lọc");
        JButton btnGhiChep = new JButton("➕ Ghi chép giao dịch");
        JButton btnNhap = new JButton("📥 Nhập từ file csv");
        JButton btnDatNganSach = new JButton("Đặt ngân sách");
        JButton btnXuat = new JButton("📤 Xuất báo cáo");
        JButton btnDoiMK = new JButton("Đổi mật khẩu");
        JButton btnDangXuat = new JButton("Đăng xuất");
        toolBar.add(btnLoc);
        toolBar.add(btnBoLoc);
        toolBar.add(btnGhiChep);
        toolBar.add(btnNhap);
        toolBar.add(btnDatNganSach);
        toolBar.add(btnXuat);
        toolBar.add(btnDoiMK);
        toolBar.addSeparator();
        toolBar.add(btnDangXuat);
        top.add(toolBar, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);

        // ======= Khu vực chính: bảng giao dịch + biểu đồ =======
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(570);

        // Trái: điều hướng tháng + bảng giao dịch
        JPanel left = new JPanel(new BorderLayout(6,6));
        JPanel panelMonth = new JPanel();
        JButton btnPrev = new JButton("<");
        JButton btnNext = new JButton(">");
        JLabel lblThangNam = new JLabel();
        updateLabelThang(lblThangNam);
        panelMonth.add(btnPrev);
        panelMonth.add(lblThangNam);
        panelMonth.add(btnNext);
        left.add(panelMonth, BorderLayout.NORTH);

        // Bảng giao dịch (ẩn cột ID)
        tableModel = new DefaultTableModel(new String[]{"ID","Ngày","Loại","Danh mục","Số tiền","Ghi chú"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));   // chữ trong bảng
        table.setRowHeight(24);                                  // tăng chiều cao dòng
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 15));  // header đậm hơn
        table.removeColumn(table.getColumnModel().getColumn(0)); // ẩn cột ID
        left.add(new JScrollPane(table), BorderLayout.CENTER);

        // Dưới bảng: tổng thu/chi/số dư
        JPanel bottomLeft = new JPanel(new GridLayout(1,3,8,8));
        lblTongThu = new JLabel("Tổng thu: 0");
        lblTongChi = new JLabel("Tổng chi: 0");
        lblSoDu = new JLabel("Số dư: 0");
        bottomLeft.add(lblTongThu);
        bottomLeft.add(lblTongChi);
        bottomLeft.add(lblSoDu);
        left.add(bottomLeft, BorderLayout.SOUTH);

        split.setLeftComponent(left);

        // Phải: biểu đồ
        chartPanel = new ChartPanelTheoDanhMuc();
        JPanel chartWrapper = new JPanel(new BorderLayout());
        chartWrapper.add(chartPanel, BorderLayout.CENTER);
        // Kích thước biểu đồ cố định, không phình ra khi Maximize
        chartWrapper.setPreferredSize(new Dimension(320, 400));
        // Thêm vào split pane
        split.setRightComponent(chartWrapper);
        // Ưu tiên mở rộng bên trái (bảng giao dịch)
        split.setResizeWeight(1.0);
        // Giảm size thanh chia
        split.setDividerSize(6);

        add(split, BorderLayout.CENTER);

        // ======= Sự kiện nút =======
        btnLoc.addActionListener(e -> {
            new LocGiaoDichDialog(this, user, service, tableModel);
        });
        
        btnBoLoc.addActionListener(e -> {
            refreshDuLieu(); // gọi lại dữ liệu gốc của tháng
        });
        
        btnPrev.addActionListener(e -> {
            if (month == 1) { month = 12; year--; }
            else month--;
            refreshDuLieu();
            updateLabelThang(lblThangNam);
        });

        btnNext.addActionListener(e -> {
            if (month == 12) { month = 1; year++; }
            else month++;
            refreshDuLieu();
            updateLabelThang(lblThangNam);
        });

        btnGhiChep.addActionListener(e -> {
            new FormGiaoDichDialog(this, user);
            refreshDuLieu();
        });
        
        btnNhap.addActionListener(e -> importFromCSV());
        
        btnDatNganSach.addActionListener(e -> new DatNganSachDialog(this, user.getId(), month, year));
        
        btnXuat.addActionListener(e -> {
            SelectMonthDialog dialog = new SelectMonthDialog(this);
            dialog.setVisible(true);

            if (!dialog.isConfirmed()) return;

            int month = dialog.getSelectedMonth();
            int year = dialog.getSelectedYear();

            exportExcelReport(month, year);
        });
        
        btnDoiMK.addActionListener(e -> {
            DoiMatKhauDialog dlg = new DoiMatKhauDialog(this, true, user);
            dlg.setLocationRelativeTo(this);
            dlg.setVisible(true);
        });


        btnDangXuat.addActionListener(e -> {
            int opt = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn đăng xuất?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (opt == JOptionPane.YES_OPTION) {
                utils.SessionManager.clearSession(); // Xóa session
                this.dispose();
                new ui.DangNhapFrame();
            }
        });

        // ======= Double-click mở form sửa / xoá =======
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row != -1) {
                        int id = (int) tableModel.getValueAt(row, 0); // cột ID
                        GiaoDich gd = new TransactionDAO().getById(id);
                        new FormGiaoDichDialog(MainFrame.this, user, gd);
                        refreshDuLieu();
                    }
                }
            }
        });

        // ======= Tải dữ liệu ban đầu =======
        refreshDuLieu();
        setVisible(true);
    }

    // Cập nhật tiêu đề tháng
    private void updateLabelThang(JLabel lbl) {
        lbl.setText(String.format("Tháng %02d - %04d", month, year));
    }

    // Load dữ liệu vào bảng
    public void refreshDuLieu() {
        tableModel.setRowCount(0);
        List<GiaoDich> ds = service.layGiaoDichTheoThang(user.getId(), year, month);
        dao.CategoryDAO catDAO = new dao.CategoryDAO();
        
        // Dùng DecimalFormat để định dạng số có dấu chấm ngăn cách
        DecimalFormat df = new DecimalFormat("#,###");
        df.setGroupingUsed(true);
        df.setGroupingSize(3);

        for (GiaoDich g : ds) {
            DanhMuc dm = catDAO.getById(g.getCategoryId());
            tableModel.addRow(new Object[]{
                    g.getId(),
                    g.getNgay(),
                    g.getLoai(),
                    dm != null ? dm.getTen() : "Khác",
                    df.format(g.getSoTien()),
                    g.getGhiChu()
            });
        }

        double tongThu = service.getTongTheoLoai(user.getId(), year, month, "Thu");
        double tongChi = service.getTongTheoLoai(user.getId(), year, month, "Chi");
        lblTongThu.setText("Tổng thu: " + df.format(tongThu));
        lblTongChi.setText("Tổng chi: " + df.format(tongChi));
        lblSoDu.setText("Số dư: " + df.format(tongThu - tongChi));

        chartPanel.updateData(service.getChiTheoDanhMuc(user.getId(), year, month));
        
    }
    
    private void importFromCSV() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        DateTimeFormatter csvFmt = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        DateTimeFormatter dbFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            CategoryDAO catDAO = new CategoryDAO();

            while ((line = br.readLine()) != null) {
                String[] arr = line.split(",");

                if (arr.length < 5) continue;

                String ngayCSV = arr[0].trim();     // dd-MM-yyyy
                String loai = arr[1].trim();
                String tenDanhMuc = arr[2].trim();
                double soTien = Double.parseDouble(arr[3].trim().replace(",", ""));
                String ghiChu = arr[4].trim();

                // convert dd-MM-yyyy -> yyyy-MM-dd
//                LocalDate d = LocalDate.parse(ngayCSV, csvFmt);
//                String ngayDB = d.format(dbFmt);

                // Tìm categoryId theo tên
                List<DanhMuc> ds = catDAO.getCategoriesByLoai(loai);
                int catId = ds.stream()
                        .filter(dm -> dm.getTen().equalsIgnoreCase(tenDanhMuc))
                        .map(DanhMuc::getId)
                        .findFirst()
                        .orElse(-1);

                if (catId == -1) continue; // không có danh mục

                GiaoDich gd = new GiaoDich(
                        0,
                        user.getId(),
                        catId,
                        loai,
                        soTien,
                        ngayCSV,
                        ghiChu
                );

                service.themGiaoDich(gd);
            }

            JOptionPane.showMessageDialog(this, "Nhập dữ liệu thành công!");
            refreshDuLieu();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi đọc file!");
        }
    }
    
    private void exportExcelReport(int month, int year) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("BaoCaoChiTieu_" + month + "_" + year + ".xlsx"));
        int result = chooser.showSaveDialog(null);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();

        try (XSSFWorkbook wb = new XSSFWorkbook()) {

            // ========================================
            // PART 1 – Lấy dữ liệu & thống kê
            // ========================================
            List<GiaoDich> list = new TransactionDAO().getAllByUser(user.getId());
            CategoryDAO catDAO = new CategoryDAO();
            DateTimeFormatter df = DateTimeFormatter.ofPattern("dd-MM-yyyy");

            double tongThu = 0, tongChi = 0;

            Map<String, Double> chiTheoDanhMuc = new HashMap<>();
            List<GiaoDich> listFiltered = new ArrayList<>();

            for (GiaoDich g : list) {
                LocalDate d = LocalDate.parse(g.getNgay(), df);

                if (d.getMonthValue() == month && d.getYear() == year) {
                    listFiltered.add(g);

                    if (g.getLoai().equals("Thu"))
                        tongThu += g.getSoTien();
                    else {
                        tongChi += g.getSoTien();
                        // Gộp theo danh mục
                        String dm = catDAO.getById(g.getCategoryId()).getTen();
                        chiTheoDanhMuc.put(dm, chiTheoDanhMuc.getOrDefault(dm, 0.0) + g.getSoTien());
                    }
                }
            }

            double soDu = tongThu - tongChi;

            // Tìm danh mục chi nhiều nhất
            String topDM = "";
            double maxChi = 0;
            for (var e : chiTheoDanhMuc.entrySet()) {
                if (e.getValue() > maxChi) {
                    maxChi = e.getValue();
                    topDM = e.getKey();
                }
            }

            // Style dùng chung cho tiền và %
            DataFormat dataFormat = wb.createDataFormat();

            CellStyle moneyStyle = wb.createCellStyle();
            moneyStyle.setDataFormat(dataFormat.getFormat("#,##0"));

            CellStyle percentStyle = wb.createCellStyle();
            percentStyle.setDataFormat(dataFormat.getFormat("0%"));

            // ========================================
            // PART 2 – Tạo Sheet 1: Tổng quan
            // ========================================
            XSSFSheet s1 = wb.createSheet("Tổng quan");

            CellStyle bold = wb.createCellStyle();
            XSSFFont f = wb.createFont();
            f.setBold(true);
            f.setFontHeight(14);
            bold.setFont(f);

            int r = 0;

            Row t = s1.createRow(r++);
            Cell c = t.createCell(0);
            c.setCellValue("BÁO CÁO THU CHI THÁNG " + month + "/" + year);
            c.setCellStyle(bold);
            // merge rộng hơn để đủ chỗ hiển thị
            s1.addMergedRegion(new CellRangeAddress(0, 0, 0, 4));

            // Tổng thu
            Row rowThu = s1.createRow(r++);
            rowThu.createCell(0).setCellValue("Tổng thu:");
            Cell cellThu = rowThu.createCell(1);
            cellThu.setCellValue(tongThu);
            cellThu.setCellStyle(moneyStyle);

            // Tổng chi
            Row rowChi = s1.createRow(r++);
            rowChi.createCell(0).setCellValue("Tổng chi:");
            Cell cellChi = rowChi.createCell(1);
            cellChi.setCellValue(tongChi);
            cellChi.setCellStyle(moneyStyle);

            // Số dư
            Row rowDu = s1.createRow(r++);
            rowDu.createCell(0).setCellValue("Số dư:");
            Cell cellDu = rowDu.createCell(1);
            cellDu.setCellValue(soDu);
            cellDu.setCellStyle(moneyStyle);

            // Danh mục chi nhiều nhất
            Row rowTop = s1.createRow(r++);
            rowTop.createCell(0).setCellValue("Danh mục chi nhiều nhất: " + topDM);
            Cell cellTop = rowTop.createCell(1);
            cellTop.setCellValue(maxChi);
            cellTop.setCellStyle(moneyStyle);

            r += 2;

            // Tạo bảng dữ liệu chi theo danh mục để làm biểu đồ
            Row h = s1.createRow(r++);
            h.createCell(0).setCellValue("Danh mục");
            h.createCell(1).setCellValue("Số tiền");

            int chartStart = r;

            for (var e : chiTheoDanhMuc.entrySet()) {
                Row rr = s1.createRow(r++);
                rr.createCell(0).setCellValue(e.getKey());
                Cell moneyCell = rr.createCell(1);
                moneyCell.setCellValue(e.getValue());
                moneyCell.setCellStyle(moneyStyle);
            }

            int chartEnd = r - 1;

            // auto size để không mất ký tự
            s1.autoSizeColumn(0);
            s1.autoSizeColumn(1);

            // ========================================
            // PART 3 – Biểu đồ tròn
            // ========================================
            XSSFDrawing drawing = (XSSFDrawing) s1.createDrawingPatriarch();
            // đẩy biểu đồ sang phải hơn để không che text
            XSSFClientAnchor anchor = new XSSFClientAnchor(
                    0, 0, 0, 0, 6, 1, 12, 20
            );
            XSSFChart chart = drawing.createChart(anchor);
            chart.setTitleText("Tỷ lệ chi theo danh mục");

            XDDFChartLegend legend = chart.getOrAddLegend();
            legend.setPosition(LegendPosition.RIGHT);

            XDDFDataSource<String> dsDM =
                    XDDFDataSourcesFactory.fromStringCellRange(s1,
                            new CellRangeAddress(chartStart, chartEnd, 0, 0));

            XDDFNumericalDataSource<Double> dsTien =
                    XDDFDataSourcesFactory.fromNumericCellRange(s1,
                            new CellRangeAddress(chartStart, chartEnd, 1, 1));

            XDDFPieChartData pie = (XDDFPieChartData) chart.createData(ChartTypes.PIE, null, null);
            pie.setVaryColors(true);

            XDDFPieChartData.Series series = (XDDFPieChartData.Series) pie.addSeries(dsDM, dsTien);
            chart.plot(pie);

            // ========================================
            // PART 4 – Sheet 2: Chi tiết giao dịch
            // ========================================
            Sheet s2 = wb.createSheet("Chi tiết giao dịch");
            // chỉ còn: Ngày, Loại, Danh mục, Số tiền, Ghi chú
            String[] cols = {"Ngày", "Loại", "Danh mục", "Số tiền", "Ghi chú"};

            Row header2 = s2.createRow(0);
            for (int i = 0; i < cols.length; i++) {
                Cell cell = header2.createCell(i);
                cell.setCellValue(cols[i]);
                cell.setCellStyle(bold);
            }

            int idx = 1;

            for (GiaoDich g : listFiltered) {
                Row row = s2.createRow(idx++);

                row.createCell(0).setCellValue(g.getNgay());
                row.createCell(1).setCellValue(g.getLoai());
                row.createCell(2).setCellValue(catDAO.getById(g.getCategoryId()).getTen());

                Cell moneyCell = row.createCell(3);
                moneyCell.setCellValue(g.getSoTien());
                moneyCell.setCellStyle(moneyStyle);

                row.createCell(4).setCellValue(g.getGhiChu());
            }

            for (int i = 0; i < cols.length; i++) s2.autoSizeColumn(i);

            // ========================================
            // PART 5 – Sheet 3: Thống kê theo danh mục
            // ========================================
            Sheet s3 = wb.createSheet("Thống kê danh mục");

            Row h3 = s3.createRow(0);
            Cell h3c0 = h3.createCell(0);
            h3c0.setCellValue("Danh mục");
            h3c0.setCellStyle(bold);

            Cell h3c1 = h3.createCell(1);
            h3c1.setCellValue("Số tiền");
            h3c1.setCellStyle(bold);

            Cell h3c2 = h3.createCell(2);
            h3c2.setCellValue("Tỷ lệ");
            h3c2.setCellStyle(bold);

            int r3 = 1;
            for (var e : chiTheoDanhMuc.entrySet()) {
                Row row = s3.createRow(r3);
                row.createCell(0).setCellValue(e.getKey());

                Cell moneyCell = row.createCell(1);
                moneyCell.setCellValue(e.getValue());
                moneyCell.setCellStyle(moneyStyle);

                // Tỷ lệ = B(row) / SUM(B:B)
                Cell pctCell = row.createCell(2);
                pctCell.setCellFormula("B" + (r3 + 1) + "/SUM(B:B)");
                pctCell.setCellStyle(percentStyle);

                r3++;
            }

            for (int i = 0; i < 3; i++) s3.autoSizeColumn(i);

            // Lưu file
            try (FileOutputStream fos = new FileOutputStream(file)) {
                wb.write(fos);
            }

            JOptionPane.showMessageDialog(null, "Xuất báo cáo thành công!");

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Lỗi khi xuất báo cáo!");
        }
    }


}
