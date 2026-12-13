
package model;

import java.time.LocalDateTime;

public class PhieuNhap {

    private int maPN;
    private String soPhieuNhap;
    private int maNCC;
    private String nguoiLap;
    private LocalDateTime ngayNhap;
    private String ghiChu;

    public PhieuNhap() {
    }

    public PhieuNhap(int maPN, String soPhieuNhap, int maNCC,
                     String nguoiLap, LocalDateTime ngayNhap,
                     String ghiChu) {
        this.maPN = maPN;
        this.soPhieuNhap = soPhieuNhap;
        this.maNCC = maNCC;
        this.nguoiLap = nguoiLap;
        this.ngayNhap = ngayNhap;
        this.ghiChu = ghiChu;
    }

    public int getMaPN() {
        return maPN;
    }

    public void setMaPN(int maPN) {
        this.maPN = maPN;
    }

    public String getSoPhieuNhap() {
        return soPhieuNhap;
    }

    public void setSoPhieuNhap(String soPhieuNhap) {
        this.soPhieuNhap = soPhieuNhap;
    }

    public int getMaNCC() {
        return maNCC;
    }

    public void setMaNCC(int maNCC) {
        this.maNCC = maNCC;
    }

    public String getNguoiLap() {
        return nguoiLap;
    }

    public void setNguoiLap(String nguoiLap) {
        this.nguoiLap = nguoiLap;
    }

    public LocalDateTime getNgayNhap() {
        return ngayNhap;
    }

    public void setNgayNhap(LocalDateTime ngayNhap) {
        this.ngayNhap = ngayNhap;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
}
