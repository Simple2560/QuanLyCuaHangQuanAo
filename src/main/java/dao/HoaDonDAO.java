
package dao;

import com.mycompany.quanlycuahangquanao.connection.DatabaseConnection;
import model.HoaDon;
import model.ChiTietHoaDon;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class HoaDonDAO {

    // Tao hoa don va luu chi tiet trong cung mot transaction
    public int taoHoaDon(HoaDon hd, List<ChiTietHoaDon> chiTiet)
            throws SQLException {

        if (hd == null) {
            throw new IllegalArgumentException("Hóa đơn không hợp lệ!");
        }

        if (chiTiet == null || chiTiet.isEmpty()) {
            throw new IllegalArgumentException(
                    "Hóa đơn phải có ít nhất một sản phẩm!"
            );
        }

        if (hd.getSoHoaDon() == null
                || hd.getSoHoaDon().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Số hóa đơn không được để trống!"
            );
        }

        for (ChiTietHoaDon ct : chiTiet) {
            if (ct == null || ct.getMaSP() <= 0
                    || ct.getSoLuong() <= 0
                    || ct.getDonGia() == null
                    || ct.getDonGia().signum() < 0) {
                throw new IllegalArgumentException(
                        "Thông tin sản phẩm trong hóa đơn không hợp lệ!"
                );
            }
        }

        String sqlHoaDon = """
                INSERT INTO dbo.HoaDon
                (SoHoaDon, MaKH, NguoiLap,
                 PhuongThucThanhToan, GhiChu)
                OUTPUT INSERTED.MaHD
                VALUES (?, ?, ?, ?, ?)
                """;

        String sqlTruKho = """
                UPDATE dbo.SanPham
                SET SoLuongTon = SoLuongTon - ?
                WHERE MaSP = ? AND SoLuongTon >= ?
                """;

        String sqlChiTiet = """
                INSERT INTO dbo.ChiTietHoaDon
                (MaHD, MaSP, SoLuong, DonGia)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                int maHD;

                // 1. Luu hoa don
                try (PreparedStatement ps = conn.prepareStatement(sqlHoaDon)) {

                    ps.setString(1, hd.getSoHoaDon());

                    if (hd.getMaKH() == null) {
                        ps.setNull(2, Types.INTEGER);
                    } else {
                        ps.setInt(2, hd.getMaKH());
                    }

                    ps.setString(3, hd.getNguoiLap());
                    ps.setString(4, hd.getPhuongThucThanhToan());
                    ps.setString(5, hd.getGhiChu());

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                    "Không lấy được mã hóa đơn!"
                            );
                        }

                        maHD = rs.getInt("MaHD");
                    }
                }

                // 2. Tru ton kho va luu chi tiet
                try (PreparedStatement psKho =
                             conn.prepareStatement(sqlTruKho);
                     PreparedStatement psCT =
                             conn.prepareStatement(sqlChiTiet)) {

                    for (ChiTietHoaDon ct : chiTiet) {

                        psKho.setInt(1, ct.getSoLuong());
                        psKho.setInt(2, ct.getMaSP());
                        psKho.setInt(3, ct.getSoLuong());

                        int ketQuaKho = psKho.executeUpdate();

                        if (ketQuaKho != 1) {
                            throw new SQLException(
                                    "Sản phẩm " + ct.getMaSanPham()
                                    + " không tồn tại hoặc không đủ hàng!"
                            );
                        }

                        psCT.setInt(1, maHD);
                        psCT.setInt(2, ct.getMaSP());
                        psCT.setInt(3, ct.getSoLuong());
                        psCT.setBigDecimal(4, ct.getDonGia());

                        psCT.executeUpdate();
                    }
                }

                // 3. Hoan tat giao dich
                conn.commit();

                return maHD;

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // Lay danh sach hoa don
    public List<HoaDon> layTatCa() throws SQLException {

        List<HoaDon> danhSach = new ArrayList<>();

        String sql = """
                SELECT MaHD, SoHoaDon, MaKH, NguoiLap,
                       NgayLap, PhuongThucThanhToan, GhiChu
                FROM dbo.HoaDon
                ORDER BY MaHD DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                int maKHValue = rs.getInt("MaKH");
                Integer maKH = rs.wasNull() ? null : maKHValue;

                Timestamp timestamp = rs.getTimestamp("NgayLap");

                danhSach.add(new HoaDon(
                        rs.getInt("MaHD"),
                        rs.getString("SoHoaDon"),
                        maKH,
                        rs.getString("NguoiLap"),
                        timestamp == null ? null : timestamp.toLocalDateTime(),
                        rs.getString("PhuongThucThanhToan"),
                        rs.getString("GhiChu")
                ));
            }
        }

        return danhSach;
    }
}
