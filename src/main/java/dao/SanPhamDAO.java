
package dao;

import com.mycompany.quanlycuahangquanao.connection.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.SanPham;

public class SanPhamDAO {

    private SanPham docSanPham(ResultSet rs) throws SQLException {
        int maNCCValue = rs.getInt("MaNCC");
        Integer maNCC = rs.wasNull() ? null : maNCCValue;

        return new SanPham(
                rs.getInt("MaSP"),
                rs.getString("MaSanPham"),
                rs.getString("TenSP"),
                rs.getInt("MaDanhMuc"),
                maNCC,
                rs.getString("KichThuoc"),
                rs.getString("MauSac"),
                rs.getBigDecimal("GiaNhap"),
                rs.getBigDecimal("GiaBan"),
                rs.getInt("SoLuongTon"),
                rs.getBoolean("TrangThai")
        );
    }

    // Lay tat ca san pham
    public List<SanPham> layTatCa() throws SQLException {
        List<SanPham> danhSach = new ArrayList<>();

        String sql = "SELECT * FROM dbo.SanPham ORDER BY MaSP DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                danhSach.add(docSanPham(rs));
            }
        }

        return danhSach;
    }

    // Tim kiem san pham
    public List<SanPham> timKiem(String tuKhoa) throws SQLException {
        List<SanPham> danhSach = new ArrayList<>();

        String sql = """
                SELECT * FROM dbo.SanPham
                WHERE MaSanPham LIKE ?
                   OR TenSP LIKE ?
                   OR MauSac LIKE ?
                ORDER BY MaSP DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String key = "%" + tuKhoa.trim() + "%";

            ps.setString(1, key);
            ps.setString(2, key);
            ps.setString(3, key);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(docSanPham(rs));
                }
            }
        }

        return danhSach;
    }

    // Them san pham
    public int them(SanPham sp) throws SQLException {
        String sql = """
                INSERT INTO dbo.SanPham
                (MaSanPham, TenSP, MaDanhMuc, MaNCC,
                 KichThuoc, MauSac, GiaNhap, GiaBan,
                 SoLuongTon, TrangThai)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, sp.getMaSanPham());
            ps.setString(2, sp.getTenSP());
            ps.setInt(3, sp.getMaDanhMuc());

            if (sp.getMaNCC() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, sp.getMaNCC());
            }

            ps.setString(5, sp.getKichThuoc());
            ps.setString(6, sp.getMauSac());
            ps.setBigDecimal(7, sp.getGiaNhap());
            ps.setBigDecimal(8, sp.getGiaBan());
            ps.setInt(9, sp.getSoLuongTon());
            ps.setBoolean(10, sp.isTrangThai());

            return ps.executeUpdate();
        }
    }

    // Cap nhat san pham
    public int capNhat(SanPham sp) throws SQLException {
        String sql = """
                UPDATE dbo.SanPham
                SET MaSanPham = ?,
                    TenSP = ?,
                    MaDanhMuc = ?,
                    MaNCC = ?,
                    KichThuoc = ?,
                    MauSac = ?,
                    GiaNhap = ?,
                    GiaBan = ?,
                    SoLuongTon = ?,
                    TrangThai = ?
                WHERE MaSP = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, sp.getMaSanPham());
            ps.setString(2, sp.getTenSP());
            ps.setInt(3, sp.getMaDanhMuc());

            if (sp.getMaNCC() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, sp.getMaNCC());
            }

            ps.setString(5, sp.getKichThuoc());
            ps.setString(6, sp.getMauSac());
            ps.setBigDecimal(7, sp.getGiaNhap());
            ps.setBigDecimal(8, sp.getGiaBan());
            ps.setInt(9, sp.getSoLuongTon());
            ps.setBoolean(10, sp.isTrangThai());
            ps.setInt(11, sp.getMaSP());

            return ps.executeUpdate();
        }
    }

    // Xoa san pham
    public int xoa(int maSP) throws SQLException {
        String sql = "DELETE FROM dbo.SanPham WHERE MaSP = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maSP);
            return ps.executeUpdate();
        }
    }
}
