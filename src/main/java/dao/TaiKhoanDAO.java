
package dao;

import com.mycompany.quanlycuahangquanao.connection.DatabaseConnection;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HexFormat;
import java.util.Locale;

public class TaiKhoanDAO {

    public static class ThongTinDangNhap {
        private final String hoTen;
        private final String vaiTro;

        public ThongTinDangNhap(String hoTen, String vaiTro) {
            this.hoTen = hoTen;
            this.vaiTro = vaiTro;
        }

        public String getHoTen() {
            return hoTen;
        }

        public String getVaiTro() {
            return vaiTro;
        }
    }

    // Ma hoa mat khau bang SHA-256 va Salt
    private String bamMatKhau(String matKhau, String salt)
            throws NoSuchAlgorithmException {

        String duLieu = matKhau + salt;

        MessageDigest md = MessageDigest.getInstance("SHA-256");

        byte[] hash = md.digest(
                duLieu.getBytes(StandardCharsets.UTF_8)
        );

        return HexFormat.of()
                .withUpperCase()
                .formatHex(hash);
    }

    // Kiem tra dang nhap
    public ThongTinDangNhap dangNhap(
            String tenDangNhap,
            String matKhau
    ) throws SQLException, NoSuchAlgorithmException {

        String sql = """
                SELECT MatKhauHash, Salt, HoTen, VaiTro
                FROM dbo.TaiKhoan
                WHERE TenDangNhap = ?
                  AND TrangThai = 1
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tenDangNhap);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String hashTrongDB =
                            rs.getString("MatKhauHash");

                    String salt = rs.getString("Salt");

                    String hashNhap = bamMatKhau(
                            matKhau,
                            salt
                    );

                    boolean hopLe = MessageDigest.isEqual(
                            hashNhap.getBytes(StandardCharsets.US_ASCII),
                            hashTrongDB.toUpperCase(Locale.ROOT)
                                    .getBytes(StandardCharsets.US_ASCII)
                    );

                    if (hopLe) {
                        return new ThongTinDangNhap(
                                rs.getString("HoTen"),
                                rs.getString("VaiTro")
                        );
                    }
                }
            }
        }

        return null;
    }
    
    // DOI MAT KHAU
    public boolean doiMatKhau(
            String tenDangNhap,
            String matKhauCu,
            String matKhauMoi
    ) throws SQLException, NoSuchAlgorithmException {

        String sqlTim = """
                SELECT MatKhauHash, Salt
                FROM dbo.TaiKhoan
                WHERE TenDangNhap = ?
                  AND TrangThai = 1
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlTim)) {

            ps.setString(1, tenDangNhap);

            String hashCu;
            String salt;

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }

                hashCu = rs.getString("MatKhauHash");
                salt = rs.getString("Salt");
            }

            String hashNhap = bamMatKhau(matKhauCu, salt);

            if (!MessageDigest.isEqual(
                    hashNhap.getBytes(StandardCharsets.US_ASCII),
                    hashCu.getBytes(StandardCharsets.US_ASCII))) {
                return false;
            }

            String hashMoi = bamMatKhau(matKhauMoi, salt);

            String sqlUpdate = """
                    UPDATE dbo.TaiKhoan
                    SET MatKhauHash = ?
                    WHERE TenDangNhap = ?
                      AND MatKhauHash = ?
                      AND TrangThai = 1
                    """;

            try (PreparedStatement update =
                         conn.prepareStatement(sqlUpdate)) {

                update.setString(1, hashMoi);
                update.setString(2, tenDangNhap);
                update.setString(3, hashCu);

                return update.executeUpdate() == 1;
            }
        }
    }

}
