package model;

public class NguoiDung {
    private int id;
    private String tenNguoiDung;
    private String taiKhoan;
    private String matKhau;

    public NguoiDung(int id, String tenNguoiDung, String taiKhoan, String matKhau) {
        this.id = id;
        this.tenNguoiDung = tenNguoiDung;
        this.taiKhoan = taiKhoan;
        this.matKhau = matKhau;
    }

    public int getId() { return id; }
    public String getTenNguoiDung() { return tenNguoiDung; }
    public String getTaiKhoan() { return taiKhoan; }
    public String getMatKhau() { return matKhau; }
    public void setMatKhau(String mk) { this.matKhau = mk; }
}
