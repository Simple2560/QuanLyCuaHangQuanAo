
package model;

import java.math.BigDecimal;

public class SanPham {

    private int maSP;
    private String maSanPham;
    private String tenSP;
    private int maDanhMuc;
    private Integer maNCC;
    private String kichThuoc;
    private String mauSac;
    private BigDecimal giaNhap;
    private BigDecimal giaBan;
    private int soLuongTon;
    private boolean trangThai;

    public SanPham() {
    }

    public SanPham(int maSP, String maSanPham, String tenSP,
            int maDanhMuc, Integer maNCC, String kichThuoc,
            String mauSac, BigDecimal giaNhap, BigDecimal giaBan,
            int soLuongTon, boolean trangThai) {
        this.maSP = maSP;
        this.maSanPham = maSanPham;
        this.tenSP = tenSP;
        this.maDanhMuc = maDanhMuc;
        this.maNCC = maNCC;
        this.kichThuoc = kichThuoc;
        this.mauSac = mauSac;
        this.giaNhap = giaNhap;
        this.giaBan = giaBan;
        this.soLuongTon = soLuongTon;
        this.trangThai = trangThai;
    }

    public int getMaSP() { return maSP; }
    public void setMaSP(int maSP) { this.maSP = maSP; }

    public String getMaSanPham() { return maSanPham; }
    public void setMaSanPham(String maSanPham) {
        this.maSanPham = maSanPham;
    }

    public String getTenSP() { return tenSP; }
    public void setTenSP(String tenSP) { this.tenSP = tenSP; }

    public int getMaDanhMuc() { return maDanhMuc; }
    public void setMaDanhMuc(int maDanhMuc) {
        this.maDanhMuc = maDanhMuc;
    }

    public Integer getMaNCC() { return maNCC; }
    public void setMaNCC(Integer maNCC) { this.maNCC = maNCC; }

    public String getKichThuoc() { return kichThuoc; }
    public void setKichThuoc(String kichThuoc) {
        this.kichThuoc = kichThuoc;
    }

    public String getMauSac() { return mauSac; }
    public void setMauSac(String mauSac) { this.mauSac = mauSac; }

    public BigDecimal getGiaNhap() { return giaNhap; }
    public void setGiaNhap(BigDecimal giaNhap) {
        this.giaNhap = giaNhap;
    }

    public BigDecimal getGiaBan() { return giaBan; }
    public void setGiaBan(BigDecimal giaBan) {
        this.giaBan = giaBan;
    }

    public int getSoLuongTon() { return soLuongTon; }
    public void setSoLuongTon(int soLuongTon) {
        this.soLuongTon = soLuongTon;
    }

    public boolean isTrangThai() { return trangThai; }
    public void setTrangThai(boolean trangThai) {
        this.trangThai = trangThai;
    }
}
