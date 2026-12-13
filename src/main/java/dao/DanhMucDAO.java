
package dao;

import com.mycompany.quanlycuahangquanao.connection.DatabaseConnection;
import model.DanhMucSanPham;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DanhMucDAO {

    // Lay tat ca danh muc
    public List<DanhMucSanPham> layTatCa() throws SQLException {

        List<DanhMucSanPham> danhSach = new ArrayList<>();

        String sql = """
                SELECT MaDanhMuc, TenDanhMuc, MoTa
                FROM dbo.DanhMucSanPham
                ORDER BY MaDanhMuc DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                danhSach.add(new DanhMucSanPham(
                        rs.getInt("MaDanhMuc"),
                        rs.getString("TenDanhMuc"),
                        rs.getString("MoTa")
                ));
            }
        }

        return danhSach;
    }

    // Tim kiem danh muc
    public List<DanhMucSanPham> timKiem(String tuKhoa)
            throws SQLException {

        List<DanhMucSanPham> danhSach = new ArrayList<>();

        String sql = """
                SELECT MaDanhMuc, TenDanhMuc, MoTa
                FROM dbo.DanhMucSanPham
                WHERE TenDanhMuc LIKE ?
                   OR MoTa LIKE ?
                ORDER BY MaDanhMuc DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String key = "%" + tuKhoa.trim() + "%";

            ps.setString(1, key);
            ps.setString(2, key);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    danhSach.add(new DanhMucSanPham(
                            rs.getInt("MaDanhMuc"),
                            rs.getString("TenDanhMuc"),
                            rs.getString("MoTa")
                    ));
                }
            }
        }

        return danhSach;
    }

    // Them danh muc
    public int them(DanhMucSanPham dm) throws SQLException {

        String sql = """
                INSERT INTO dbo.DanhMucSanPham
                (TenDanhMuc, MoTa)
                VALUES (?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, dm.getTenDanhMuc());
            ps.setString(2, dm.getMoTa());

            return ps.executeUpdate();
        }
    }

    // Cap nhat danh muc
    public int capNhat(DanhMucSanPham dm) throws SQLException {

        String sql = """
                UPDATE dbo.DanhMucSanPham
                SET TenDanhMuc = ?,
                    MoTa = ?
                WHERE MaDanhMuc = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, dm.getTenDanhMuc());
            ps.setString(2, dm.getMoTa());
            ps.setInt(3, dm.getMaDanhMuc());

            return ps.executeUpdate();
        }
    }

    // Xoa danh muc
    public int xoa(int maDanhMuc) throws SQLException {

        String sql = """
                DELETE FROM dbo.DanhMucSanPham
                WHERE MaDanhMuc = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maDanhMuc);

            return ps.executeUpdate();
        }
    }
}
