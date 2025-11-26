package service;

import dao.TransactionDAO;
import dao.CategoryDAO;
import dao.UserDAO;
import model.GiaoDich;
import model.DanhMuc;
import model.NguoiDung;

import java.util.List;

public class QuanLiChiTieu {
    private UserDAO userDAO = new UserDAO();
    private TransactionDAO txDAO = new TransactionDAO();
    private CategoryDAO catDAO = new CategoryDAO();

    public boolean dangKy(String ten, String taiKhoan, String matKhau) {
        return userDAO.dangKy(ten, taiKhoan, matKhau);
    }

    public NguoiDung dangNhap(String taiKhoan, String matKhau) {
        return userDAO.dangNhap(taiKhoan, matKhau);
    }

    public List<DanhMuc> layDanhMucTheoLoai(String loai) {
        return catDAO.getCategoriesByLoai(loai);
    }

    public boolean themGiaoDich(GiaoDich gd) {
        return txDAO.insert(gd);
    }
    
    public boolean suaGiaoDich(GiaoDich gd) {
        return new TransactionDAO().updateTransaction(gd);
    }

    public boolean xoaGiaoDich(int id) {
        return new TransactionDAO().deleteTransaction(id);
    }

    public List<GiaoDich> layGiaoDichTheoThang(int userId, int year, int month) {
        return txDAO.getByUserAndMonth(userId, year, month);
    }
    
    public List<GiaoDich> layTatCaGiaoDich(int userId) {
        return txDAO.getAllByUser(userId);
    }
    
    public NguoiDung getNguoiDungById(int id) {
        return userDAO.getById(id);
    }

    public double getTongTheoLoai(int userId, int year, int month, String loai) {
        return txDAO.getTotalByUserMonthAndLoai(userId, year, month, loai);
    }

    public List<Object[]> getChiTheoDanhMuc(int userId, int year, int month) {
        return txDAO.getSumByCategoryForMonth(userId, year, month);
    }
    
    public double getTongChiTheoDanhMuc(int userId, int categoryId, int year, int month) {
        return txDAO.getTotalByCategory(userId, categoryId, year, month);
    }
}
