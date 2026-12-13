
package model;

import java.time.LocalDateTime;

public class HoaDon {

    private int maHD;
    private String soHoaDon;
    private Integer maKH;
    private String nguoiLap;
    private LocalDateTime ngayLap;
    private String phuongThucThanhToan;
    private String ghiChu;

    public HoaDon() {
    }

    public HoaDon(int maHD, String soHoaDon, Integer maKH,
                  String nguoiLap, LocalDateTime ngayLap,
                  String phuongThucThanhToan, String ghiChu) {
        this.maHD = maHD;
        this.soHoaDon = soHoaDon;
        this.maKH = maKH;
        this.nguoiLap = nguoiLap;
        this.ngayLap = ngayLap;
        this.phuongThucThanhToan = phuongThucThanhToan;
        this.ghiChu = ghiChu;
    }

    public int getMaHD() {
        return maHD;
    }

    public void setMaHD(int maHD) {
        this.maHD = maHD;
    }

    public String getSoHoaDon() {
        return soHoaDon;
    }

    public void setSoHoaDon(String soHoaDon) {
        this.soHoaDon = soHoaDon;
    }

    public Integer getMaKH() {
        return maKH;
    }

    public void setMaKH(Integer maKH) {
        this.maKH = maKH;
    }

    public String getNguoiLap() {
        return nguoiLap;
    }

    public void setNguoiLap(String nguoiLap) {
        this.nguoiLap = nguoiLap;
    }

    public LocalDateTime getNgayLap() {
        return ngayLap;
    }

    public void setNgayLap(LocalDateTime ngayLap) {
        this.ngayLap = ngayLap;
    }

    public String getPhuongThucThanhToan() {
        return phuongThucThanhToan;
    }

    public void setPhuongThucThanhToan(String phuongThucThanhToan) {
        this.phuongThucThanhToan = phuongThucThanhToan;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
}
