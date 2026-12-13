
package view;

import com.mycompany.quanlycuahangquanao.connection.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

public class ThongKeForm extends JFrame {

    private final JTextField txtTuNgay = new JTextField(10);
    private final JTextField txtDenNgay = new JTextField(10);

    private final JLabel lblDoanhThu = new JLabel("0 đ");
    private final JLabel lblLoiNhuan = new JLabel("0 đ");
    private final JLabel lblSoHoaDon = new JLabel("0");
    private final JLabel lblSoLuongBan = new JLabel("0");
    private final JLabel lblSoMatHang = new JLabel("0");
    private final JLabel lblTonKho = new JLabel("0");
    private final JLabel lblSapHet = new JLabel("0");
    private final JLabel lblGiaTriKho = new JLabel("0 đ");

    public ThongKeForm() {

        setTitle("THỐNG KÊ CỬA HÀNG QUẦN ÁO");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        taoGiaoDien();
        thongKe();
    }

    private void taoGiaoDien() {

        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        main.setBackground(new Color(240, 244, 249));

        JLabel title = new JLabel(
                "THỐNG KÊ HOẠT ĐỘNG CỬA HÀNG",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(35, 75, 130));

        // CHON KHOANG THOI GIAN
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));

        datePanel.setBackground(Color.WHITE);
        datePanel.setBorder(BorderFactory.createTitledBorder(
                "Khoảng thời gian thống kê"
        ));

        txtTuNgay.setText(
                LocalDate.now().withDayOfMonth(1).toString()
        );

        txtDenNgay.setText(LocalDate.now().toString());

        JButton btnThongKe = new JButton("Thống kê");
        JButton btnLamMoi = new JButton("Làm mới");

        datePanel.add(new JLabel("Từ ngày (yyyy-MM-dd):"));
        datePanel.add(txtTuNgay);

        datePanel.add(new JLabel("Đến ngày:"));
        datePanel.add(txtDenNgay);

        datePanel.add(btnThongKe);
        datePanel.add(btnLamMoi);

        // CAC THE THONG KE
        JPanel cards = new JPanel(new GridLayout(2, 4, 15, 15));
        cards.setBackground(new Color(240, 244, 249));

        cards.add(taoThe("DOANH THU", lblDoanhThu,
                new Color(38, 110, 180)));

        cards.add(taoThe("LỢI NHUẬN ƯỚC TÍNH", lblLoiNhuan,
                new Color(35, 145, 95)));

        cards.add(taoThe("SỐ HÓA ĐƠN", lblSoHoaDon,
                new Color(115, 85, 180)));

        cards.add(taoThe("SẢN PHẨM ĐÃ BÁN", lblSoLuongBan,
                new Color(220, 135, 40)));

        cards.add(taoThe("MẶT HÀNG", lblSoMatHang,
                new Color(40, 130, 150)));

        cards.add(taoThe("TỔNG TỒN KHO", lblTonKho,
                new Color(90, 115, 145)));

        cards.add(taoThe("MẶT HÀNG SẮP HẾT", lblSapHet,
                new Color(190, 70, 70)));

        cards.add(taoThe("GIÁ TRỊ TỒN KHO", lblGiaTriKho,
                new Color(120, 110, 60)));

        JPanel top = new JPanel(new BorderLayout(10, 15));
        top.setOpaque(false);
        top.add(title, BorderLayout.NORTH);
        top.add(datePanel, BorderLayout.CENTER);

        main.add(top, BorderLayout.NORTH);
        main.add(cards, BorderLayout.CENTER);

        setContentPane(main);

        btnThongKe.addActionListener(e -> thongKe());

        btnLamMoi.addActionListener(e -> {
            txtTuNgay.setText(
                    LocalDate.now().withDayOfMonth(1).toString()
            );

            txtDenNgay.setText(LocalDate.now().toString());

            thongKe();
        });

        lblLoiNhuan.setToolTipText(
                "Ước tính theo giá nhập hiện tại của sản phẩm, "
                + "không phải giá vốn lịch sử tại thời điểm bán."
        );
    }

    // TAO THE THONG KE
    private JPanel taoThe(
            String ten,
            JLabel giaTri,
            Color mau
    ) {

        JPanel panel = new JPanel(new BorderLayout(8, 12));

        panel.setBackground(Color.WHITE);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(20, 12, 20, 12)
        ));

        JLabel tieuDe = new JLabel(ten, SwingConstants.CENTER);
        tieuDe.setFont(new Font("Arial", Font.BOLD, 13));
        tieuDe.setForeground(mau);

        giaTri.setFont(new Font("Arial", Font.BOLD, 19));
        giaTri.setHorizontalAlignment(SwingConstants.CENTER);
        giaTri.setForeground(new Color(45, 55, 70));

        panel.add(tieuDe, BorderLayout.NORTH);
        panel.add(giaTri, BorderLayout.CENTER);

        return panel;
    }

    // THONG KE DU LIEU
    private void thongKe() {

        try {

            LocalDate tuNgay = LocalDate.parse(
                    txtTuNgay.getText().trim()
            );

            LocalDate denNgay = LocalDate.parse(
                    txtDenNgay.getText().trim()
            );

            if (tuNgay.isAfter(denNgay)) {
                throw new IllegalArgumentException(
                        "Ngày bắt đầu không được sau ngày kết thúc!"
                );
            }

            try (Connection conn = DatabaseConnection.getConnection()) {

                // THONG KE BAN HANG
                String sqlBanHang = """
                        SELECT
                            COUNT(DISTINCT hd.MaHD) AS SoHoaDon,
                            COALESCE(SUM(ct.SoLuong), 0) AS SoLuongBan,
                            COALESCE(SUM(ct.ThanhTien), 0) AS DoanhThu,
                            COALESCE(
                                SUM(ct.ThanhTien -
                                    ct.SoLuong * sp.GiaNhap),
                                0
                            ) AS LoiNhuan
                        FROM dbo.HoaDon hd
                        LEFT JOIN dbo.ChiTietHoaDon ct
                            ON hd.MaHD = ct.MaHD
                        LEFT JOIN dbo.SanPham sp
                            ON ct.MaSP = sp.MaSP
                        WHERE hd.NgayLap >= ?
                          AND hd.NgayLap < DATEADD(DAY, 1, ?)
                        """;

                try (PreparedStatement ps =
                             conn.prepareStatement(sqlBanHang)) {

                    ps.setDate(1, Date.valueOf(tuNgay));
                    ps.setDate(2, Date.valueOf(denNgay));

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {

                            lblSoHoaDon.setText(
                                    String.valueOf(
                                            rs.getInt("SoHoaDon")
                                    )
                            );

                            lblSoLuongBan.setText(
                                    String.valueOf(
                                            rs.getLong("SoLuongBan")
                                    )
                            );

                            lblDoanhThu.setText(
                                    dinhDangTien(
                                            rs.getBigDecimal("DoanhThu")
                                    )
                            );

                            lblLoiNhuan.setText(
                                    dinhDangTien(
                                            rs.getBigDecimal("LoiNhuan")
                                    )
                            );
                        }
                    }
                }

                // THONG KE TON KHO
                String sqlKho = """
                        SELECT
                            COUNT(*) AS SoMatHang,
                            COALESCE(SUM(SoLuongTon), 0) AS TongTonKho,
                            COALESCE(
                                SUM(CASE
                                    WHEN SoLuongTon <= 5 THEN 1
                                    ELSE 0
                                END), 0
                            ) AS SapHetHang,
                            COALESCE(
                                SUM(SoLuongTon * GiaNhap), 0
                            ) AS GiaTriTonKho
                        FROM dbo.SanPham
                        """;

                try (PreparedStatement ps =
                             conn.prepareStatement(sqlKho);
                     ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        lblSoMatHang.setText(
                                String.valueOf(rs.getInt("SoMatHang"))
                        );

                        lblTonKho.setText(
                                String.valueOf(rs.getLong("TongTonKho"))
                        );

                        lblSapHet.setText(
                                String.valueOf(rs.getInt("SapHetHang"))
                        );

                        lblGiaTriKho.setText(
                                dinhDangTien(
                                        rs.getBigDecimal("GiaTriTonKho")
                                )
                        );
                    }
                }
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Không thể thống kê:\n" + e.getMessage(),
                    "Thông báo lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // DINH DANG TIEN
    private String dinhDangTien(BigDecimal tien) {

        if (tien == null) {
            tien = BigDecimal.ZERO;
        }

        NumberFormat nf = NumberFormat.getNumberInstance(
                new Locale("vi", "VN")
        );

        nf.setMaximumFractionDigits(0);

        return nf.format(tien) + " đ";
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new ThongKeForm().setVisible(true);
        });
    }
}
