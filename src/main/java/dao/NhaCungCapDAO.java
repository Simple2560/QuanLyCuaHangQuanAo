
package dao;

import com.mycompany.quanlycuahangquanao.connection.DatabaseConnection;
import model.NhaCungCap;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NhaCungCapDAO {

    // Lay tat ca nha cung cap
    public List<NhaCungCap> layTatCa() throws SQLException {
        List<NhaCungCap> danhSach = new ArrayList<>();

        String sql = "SELECT * FROM dbo.NhaCungCap ORDER BY MaNCC DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                danhSach.add(new NhaCungCap(
                        rs.getInt("MaNCC"),
                        rs.getString("TenNCC"),
                        rs.getString("SDT"),
                        rs.getString("Email"),
                        rs.getString("DiaChi")
                ));
            }
        }

        return danhSach;
    }

    // Tim kiem nha cung cap
    public List<NhaCungCap> timKiem(String tuKhoa) throws SQLException {
        List<NhaCungCap> danhSach = new ArrayList<>();

        String sql = """
                SELECT * FROM dbo.NhaCungCap
                WHERE TenNCC LIKE ?
                   OR SDT LIKE ?
                   OR Email LIKE ?
                   OR DiaChi LIKE ?
                ORDER BY MaNCC DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String key = "%" + tuKhoa.trim() + "%";

            for (int i = 1; i <= 4; i++) {
                ps.setString(i, key);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(new NhaCungCap(
                            rs.getInt("MaNCC"),
                            rs.getString("TenNCC"),
                            rs.getString("SDT"),
                            rs.getString("Email"),
                            rs.getString("DiaChi")
                    ));
                }
            }
        }

        return danhSach;
    }

    // Them nha cung cap
    public int them(NhaCungCap ncc) throws SQLException {
        String sql = """
                INSERT INTO dbo.NhaCungCap
                (TenNCC, SDT, Email, DiaChi)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ncc.getTenNCC());
            ps.setString(2, ncc.getSdt());
            ps.setString(3, ncc.getEmail());
            ps.setString(4, ncc.getDiaChi());

            return ps.executeUpdate();
        }
    }

    // Cap nhat nha cung cap
    public int capNhat(NhaCungCap ncc) throws SQLException {
        String sql = """
                UPDATE dbo.NhaCungCap
                SET TenNCC = ?,
                    SDT = ?,
                    Email = ?,
                    DiaChi = ?
                WHERE MaNCC = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ncc.getTenNCC());
            ps.setString(2, ncc.getSdt());
            ps.setString(3, ncc.getEmail());
            ps.setString(4, ncc.getDiaChi());
            ps.setInt(5, ncc.getMaNCC());

            return ps.executeUpdate();
        }
    }

    // Xoa nha cung cap
    public int xoa(int maNCC) throws SQLException {
        String sql = "DELETE FROM dbo.NhaCungCap WHERE MaNCC = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maNCC);
            return ps.executeUpdate();
        }
    }
}
