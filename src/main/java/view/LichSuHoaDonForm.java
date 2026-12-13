
package view;

import com.mycompany.quanlycuahangquanao.connection.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Locale;

public class LichSuHoaDonForm extends JFrame {

    private final JTextField txtTimKiem = new JTextField();

    private final DefaultTableModel modelHoaDon =
            new DefaultTableModel(
                    new String[]{
                        "Mã HD", "Số hóa đơn", "Khách hàng",
                        "Người lập", "Ngày lập",
                        "Thanh toán", "Tổng tiền"
                    }, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final DefaultTableModel modelChiTiet =
            new DefaultTableModel(
                    new String[]{
                        "Mã SP", "Tên sản phẩm",
                        "Số lượng", "Đơn giá", "Thành tiền"
                    }, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable tableHoaDon = new JTable(modelHoaDon);
    private final JTable tableChiTiet = new JTable(modelChiTiet);

    private final JLabel lblTongTien = new JLabel("Tổng tiền: 0 đ");

    public LichSuHoaDonForm() {
        setTitle("LỊCH SỬ HÓA ĐƠN");
        setSize(1150, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        taoGiaoDien();
        loadHoaDon("");
    }

    private void taoGiaoDien() {

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel(
                "LỊCH SỬ HÓA ĐƠN BÁN HÀNG",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(new Color(35, 75, 130));

        JButton btnTimKiem = new JButton("Tìm kiếm");
        JButton btnLamMoi = new JButton("Làm mới");

        JPanel search = new JPanel(new BorderLayout(10, 10));
        search.setBorder(BorderFactory.createTitledBorder(
                "Tìm theo số hóa đơn hoặc tên khách hàng"
        ));

        JPanel searchButtons = new JPanel(new FlowLayout());
        searchButtons.add(btnTimKiem);
        searchButtons.add(btnLamMoi);

        search.add(txtTimKiem, BorderLayout.CENTER);
        search.add(searchButtons, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.add(title, BorderLayout.NORTH);
        top.add(search, BorderLayout.CENTER);

        tableHoaDon.setRowHeight(27);
        tableHoaDon.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableHoaDon.setAutoCreateRowSorter(true);

        tableChiTiet.setRowHeight(27);
        tableChiTiet.setAutoCreateRowSorter(true);

        JScrollPane scrollHoaDon = new JScrollPane(tableHoaDon);
        scrollHoaDon.setBorder(BorderFactory.createTitledBorder(
                "Danh sách hóa đơn"
        ));

        JScrollPane scrollChiTiet = new JScrollPane(tableChiTiet);
        scrollChiTiet.setBorder(BorderFactory.createTitledBorder(
                "Chi tiết sản phẩm trong hóa đơn"
        ));

        lblTongTien.setFont(new Font("Arial", Font.BOLD, 20));
        lblTongTien.setForeground(new Color(190, 40, 40));

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(lblTongTien, BorderLayout.WEST);

        JButton btnDong = new JButton("Đóng");
        bottom.add(btnDong, BorderLayout.EAST);

        JSplitPane split = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                scrollHoaDon,
                scrollChiTiet
        );

        split.setResizeWeight(0.55);

        main.add(top, BorderLayout.NORTH);
        main.add(split, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);

        setContentPane(main);

        btnTimKiem.addActionListener(e ->
                loadHoaDon(txtTimKiem.getText()));

        txtTimKiem.addActionListener(e ->
                loadHoaDon(txtTimKiem.getText()));

        btnLamMoi.addActionListener(e -> {
            txtTimKiem.setText("");
            loadHoaDon("");
        });

        btnDong.addActionListener(e -> dispose());

        tableHoaDon.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()
                    && tableHoaDon.getSelectedRow() != -1) {
                hienThiChiTiet();
            }
        });

        tableHoaDon.getColumnModel().getColumn(0)
                .setMinWidth(0);
        tableHoaDon.getColumnModel().getColumn(0)
                .setMaxWidth(0);
        tableHoaDon.getColumnModel().getColumn(0)
                .setWidth(0);
    }

    // TAI DANH SACH HOA DON
    private void loadHoaDon(String tuKhoa) {

        modelHoaDon.setRowCount(0);
        modelChiTiet.setRowCount(0);
        lblTongTien.setText("Tổng tiền: 0 đ");

        String sql = """
                SELECT
                    hd.MaHD,
                    hd.SoHoaDon,
                    COALESCE(kh.HoTen, N'Khách lẻ') AS KhachHang,
                    hd.NguoiLap,
                    hd.NgayLap,
                    hd.PhuongThucThanhToan,
                    COALESCE(SUM(ct.ThanhTien), 0) AS TongTien
                FROM dbo.HoaDon hd
                LEFT JOIN dbo.KhachHang kh
                    ON hd.MaKH = kh.MaKH
                LEFT JOIN dbo.ChiTietHoaDon ct
                    ON hd.MaHD = ct.MaHD
                WHERE
                    hd.SoHoaDon LIKE ?
                    OR COALESCE(kh.HoTen, N'') LIKE ?
                GROUP BY
                    hd.MaHD, hd.SoHoaDon, kh.HoTen,
                    hd.NguoiLap, hd.NgayLap,
                    hd.PhuongThucThanhToan
                ORDER BY hd.MaHD DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String key = "%" + tuKhoa.trim() + "%";

            ps.setString(1, key);
            ps.setString(2, key);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    modelHoaDon.addRow(new Object[]{
                        rs.getInt("MaHD"),
                        rs.getString("SoHoaDon"),
                        rs.getString("KhachHang"),
                        rs.getString("NguoiLap"),
                        rs.getTimestamp("NgayLap"),
                        rs.getString("PhuongThucThanhToan"),
                        dinhDangTien(rs.getBigDecimal("TongTien"))
                    });
                }
            }

            if (tableHoaDon.getRowCount() > 0) {
                tableHoaDon.setRowSelectionInterval(0, 0);
            }

        } catch (SQLException e) {
            baoLoi(e);
        }
    }

    // HIEN THI CHI TIET HOA DON
    private void hienThiChiTiet() {

        int row = tableHoaDon.convertRowIndexToModel(
                tableHoaDon.getSelectedRow()
        );

        int maHD = Integer.parseInt(
                modelHoaDon.getValueAt(row, 0).toString()
        );

        modelChiTiet.setRowCount(0);

        String sql = """
                SELECT
                    sp.MaSanPham,
                    sp.TenSP,
                    ct.SoLuong,
                    ct.DonGia,
                    ct.ThanhTien
                FROM dbo.ChiTietHoaDon ct
                INNER JOIN dbo.SanPham sp
                    ON ct.MaSP = sp.MaSP
                WHERE ct.MaHD = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maHD);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    modelChiTiet.addRow(new Object[]{
                        rs.getString("MaSanPham"),
                        rs.getString("TenSP"),
                        rs.getInt("SoLuong"),
                        dinhDangTien(rs.getBigDecimal("DonGia")),
                        dinhDangTien(rs.getBigDecimal("ThanhTien"))
                    });
                }
            }

            lblTongTien.setText(
                    "Tổng tiền: "
                    + modelHoaDon.getValueAt(row, 6)
            );

        } catch (SQLException e) {
            baoLoi(e);
        }
    }

    // DINH DANG TIEN
    private String dinhDangTien(java.math.BigDecimal tien) {

        if (tien == null) {
            tien = java.math.BigDecimal.ZERO;
        }

        NumberFormat nf = NumberFormat.getNumberInstance(
                new Locale("vi", "VN")
        );

        nf.setMaximumFractionDigits(0);

        return nf.format(tien) + " đ";
    }

    private void baoLoi(Exception e) {
        JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Thông báo lỗi",
                JOptionPane.ERROR_MESSAGE
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new LichSuHoaDonForm().setVisible(true)
        );
    }
}
