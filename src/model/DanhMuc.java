package model;

public class DanhMuc {
    private int id;
    private String ten;
    private String loai; // "Chi" hoặc "Thu"

    public DanhMuc(int id, String ten, String loai) {
        this.id = id;
        this.ten = ten;
        this.loai = loai;
    }

    public int getId() { return id; }
    public String getTen() { return ten; }
    public String getLoai() { return loai; }

    @Override
    public String toString() {
        return ten;
    }
}
