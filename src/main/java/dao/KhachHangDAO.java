
package dao;

import com.mycompany.quanlycuahangquanao.connection.DatabaseConnection;
import model.KhachHang;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KhachHangDAO {

    // Lay danh sach khach hang
    public List<KhachHang> layTatCa() throws SQLException {
        List<KhachHang> danhSach = new ArrayList<>();

        String sql = "SELECT * FROM dbo.KhachHang ORDER BY MaKH DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                KhachHang kh = new KhachHang(
                        rs.getInt("MaKH"),
                        rs.getString("HoTen"),
                        rs.getString("SDT"),
                        rs.getString("Email"),
                        rs.getString("DiaChi")
                );

                danhSach.add(kh);
            }
        }

        return danhSach;
    }

    // Tim kiem khach hang
    public List<KhachHang> timKiem(String tuKhoa) throws SQLException {
        List<KhachHang> danhSach = new ArrayList<>();

        String sql = """
                SELECT * FROM dbo.KhachHang
                WHERE HoTen LIKE ?
                   OR SDT LIKE ?
                   OR Email LIKE ?
                ORDER BY MaKH DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String key = "%" + tuKhoa.trim() + "%";

            ps.setString(1, key);
            ps.setString(2, key);
            ps.setString(3, key);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(new KhachHang(
                            rs.getInt("MaKH"),
                            rs.getString("HoTen"),
                            rs.getString("SDT"),
                            rs.getString("Email"),
                            rs.getString("DiaChi")
                    ));
                }
            }
        }

        return danhSach;
    }

    // Them khach hang
    public int them(KhachHang kh) throws SQLException {
        String sql = """
                INSERT INTO dbo.KhachHang
                (HoTen, SDT, Email, DiaChi)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kh.getHoTen());
            ps.setString(2, kh.getSdt());
            ps.setString(3, kh.getEmail());
            ps.setString(4, kh.getDiaChi());

            return ps.executeUpdate();
        }
    }

    // Cap nhat khach hang
    public int capNhat(KhachHang kh) throws SQLException {
        String sql = """
                UPDATE dbo.KhachHang
                SET HoTen = ?,
                    SDT = ?,
                    Email = ?,
                    DiaChi = ?
                WHERE MaKH = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kh.getHoTen());
            ps.setString(2, kh.getSdt());
            ps.setString(3, kh.getEmail());
            ps.setString(4, kh.getDiaChi());
            ps.setInt(5, kh.getMaKH());

            return ps.executeUpdate();
        }
    }

    // Xoa khach hang
    public int xoa(int maKH) throws SQLException {
        String sql = "DELETE FROM dbo.KhachHang WHERE MaKH = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maKH);

            return ps.executeUpdate();
        }
    }
}
