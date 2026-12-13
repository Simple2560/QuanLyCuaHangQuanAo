
package dao;

import com.mycompany.quanlycuahangquanao.connection.DatabaseConnection;
import model.PhieuNhap;
import model.ChiTietPhieuNhap;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class PhieuNhapDAO {

    // Tao phieu nhap va cap nhat ton kho
    public int taoPhieuNhap(
            PhieuNhap pn,
            List<ChiTietPhieuNhap> chiTiet
    ) throws SQLException {

        if (pn == null) {
            throw new IllegalArgumentException(
                    "Thông tin phiếu nhập không hợp lệ!"
            );
        }

        if (chiTiet == null || chiTiet.isEmpty()) {
            throw new IllegalArgumentException(
                    "Phiếu nhập phải có ít nhất một sản phẩm!"
            );
        }

        if (pn.getSoPhieuNhap() == null
                || pn.getSoPhieuNhap().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Số phiếu nhập không được để trống!"
            );
        }

        if (pn.getMaNCC() <= 0) {
            throw new IllegalArgumentException(
                    "Bạn chưa chọn nhà cung cấp!"
            );
        }

        for (ChiTietPhieuNhap ct : chiTiet) {
            if (ct == null || ct.getMaSP() <= 0
                    || ct.getSoLuong() <= 0
                    || ct.getDonGiaNhap() == null
                    || ct.getDonGiaNhap().signum() < 0) {
                throw new IllegalArgumentException(
                        "Thông tin sản phẩm nhập không hợp lệ!"
                );
            }
        }

        String sqlPhieuNhap = """
                INSERT INTO dbo.PhieuNhap
                (SoPhieuNhap, MaNCC, NguoiLap, GhiChu)
                OUTPUT INSERTED.MaPN
                VALUES (?, ?, ?, ?)
                """;

        String sqlChiTiet = """
                INSERT INTO dbo.ChiTietPhieuNhap
                (MaPN, MaSP, SoLuong, DonGiaNhap)
                VALUES (?, ?, ?, ?)
                """;

        String sqlCapNhatKho = """
                UPDATE dbo.SanPham
                SET SoLuongTon = SoLuongTon + ?,
                    GiaNhap = ?
                WHERE MaSP = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                int maPN;

                // 1. Tao phieu nhap
                try (PreparedStatement ps =
                        conn.prepareStatement(sqlPhieuNhap)) {

                    ps.setString(1, pn.getSoPhieuNhap());
                    ps.setInt(2, pn.getMaNCC());
                    ps.setString(3, pn.getNguoiLap());
                    ps.setString(4, pn.getGhiChu());

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                    "Không tạo được phiếu nhập!"
                            );
                        }

                        maPN = rs.getInt("MaPN");
                    }
                }

                // 2. Luu chi tiet va tang ton kho
                try (PreparedStatement psCT =
                        conn.prepareStatement(sqlChiTiet);
                     PreparedStatement psKho =
                        conn.prepareStatement(sqlCapNhatKho)) {

                    for (ChiTietPhieuNhap ct : chiTiet) {

                        // Cap nhat ton kho
                        psKho.setInt(1, ct.getSoLuong());
                        psKho.setBigDecimal(2, ct.getDonGiaNhap());
                        psKho.setInt(3, ct.getMaSP());

                        int ketQuaKho = psKho.executeUpdate();

                        if (ketQuaKho != 1) {
                            throw new SQLException(
                                    "Không tìm thấy sản phẩm "
                                    + ct.getMaSanPham()
                            );
                        }

                        // Luu chi tiet phieu nhap
                        psCT.setInt(1, maPN);
                        psCT.setInt(2, ct.getMaSP());
                        psCT.setInt(3, ct.getSoLuong());
                        psCT.setBigDecimal(4, ct.getDonGiaNhap());

                        psCT.executeUpdate();
                    }
                }

                // 3. Hoan tat giao dich
                conn.commit();

                return maPN;

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;

            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}
