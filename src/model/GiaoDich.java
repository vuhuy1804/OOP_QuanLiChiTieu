package model;

public class GiaoDich {
    private int id;
    private int userId;
    private int categoryId;
    private String loai; // "Chi" hoặc "Thu"
    private double soTien;
    private String ngay; // yyyy-MM-dd
    private String ghiChu;

    public GiaoDich(int id, int userId, int categoryId, String loai, double soTien, String ngay, String ghiChu) {
        this.id = id;
        this.userId = userId;
        this.categoryId = categoryId;
        this.loai = loai;
        this.soTien = soTien;
        this.ngay = ngay;
        this.ghiChu = ghiChu;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getCategoryId() { return categoryId; }
    public String getLoai() { return loai; }
    public double getSoTien() { return soTien; }
    public String getNgay() { return ngay; }
    public String getGhiChu() { return ghiChu; }
}
