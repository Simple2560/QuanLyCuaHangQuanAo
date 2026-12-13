
package model;

import java.math.BigDecimal;

public class ChiTietPhieuNhap {

    private int maSP;
    private String maSanPham;
    private String tenSP;
    private int soLuong;
    private BigDecimal donGiaNhap;

    public ChiTietPhieuNhap() {
    }

    public ChiTietPhieuNhap(int maSP, String maSanPham,
            String tenSP, int soLuong, BigDecimal donGiaNhap) {
        this.maSP = maSP;
        this.maSanPham = maSanPham;
        this.tenSP = tenSP;
        this.soLuong = soLuong;
        this.donGiaNhap = donGiaNhap;
    }

    public int getMaSP() {
        return maSP;
    }

    public void setMaSP(int maSP) {
        this.maSP = maSP;
    }

    public String getMaSanPham() {
        return maSanPham;
    }

    public void setMaSanPham(String maSanPham) {
        this.maSanPham = maSanPham;
    }

    public String getTenSP() {
        return tenSP;
    }

    public void setTenSP(String tenSP) {
        this.tenSP = tenSP;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public BigDecimal getDonGiaNhap() {
        return donGiaNhap;
    }

    public void setDonGiaNhap(BigDecimal donGiaNhap) {
        this.donGiaNhap = donGiaNhap;
    }

    public BigDecimal getThanhTien() {
        return donGiaNhap.multiply(
                BigDecimal.valueOf(soLuong)
        );
    }
}
