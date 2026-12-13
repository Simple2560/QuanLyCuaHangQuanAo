
package view;

import com.mycompany.quanlycuahangquanao.connection.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Locale;

public class LichSuPhieuNhapForm extends JFrame {

    private final JTextField txtTimKiem = new JTextField();

    private final DefaultTableModel modelPhieuNhap =
            new DefaultTableModel(
                    new String[]{
                        "Mã phiếu", "Số phiếu nhập",
                        "Nhà cung cấp", "Người lập",
                        "Ngày nhập", "Tổng tiền"
                    }, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final DefaultTableModel modelChiTiet =
            new DefaultTableModel(
                    new String[]{
                        "Mã sản phẩm", "Tên sản phẩm",
                        "Số lượng", "Đơn giá nhập", "Thành tiền"
                    }, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable tablePhieuNhap = new JTable(modelPhieuNhap);
    private final JTable tableChiTiet = new JTable(modelChiTiet);

    private final JLabel lblTongTien =
            new JLabel("Tổng tiền: 0 đ");

    public LichSuPhieuNhapForm() {
        setTitle("LỊCH SỬ PHIẾU NHẬP HÀNG");
        setSize(1150, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        taoGiaoDien();
        loadPhieuNhap("");
    }

    private void taoGiaoDien() {

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel(
                "LỊCH SỬ PHIẾU NHẬP HÀNG",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(new Color(35, 75, 130));

        JButton btnTimKiem = new JButton("Tìm kiếm");
        JButton btnLamMoi = new JButton("Làm mới");

        JPanel search = new JPanel(new BorderLayout(10, 10));
        search.setBorder(BorderFactory.createTitledBorder(
                "Tìm theo số phiếu hoặc tên nhà cung cấp"
        ));

        JPanel searchButtons = new JPanel(new FlowLayout());
        searchButtons.add(btnTimKiem);
        searchButtons.add(btnLamMoi);

        search.add(txtTimKiem, BorderLayout.CENTER);
        search.add(searchButtons, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.add(title, BorderLayout.NORTH);
        top.add(search, BorderLayout.CENTER);

        tablePhieuNhap.setRowHeight(27);
        tablePhieuNhap.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
        tablePhieuNhap.setAutoCreateRowSorter(true);

        tableChiTiet.setRowHeight(27);
        tableChiTiet.setAutoCreateRowSorter(true);

        JScrollPane scrollPhieuNhap = new JScrollPane(tablePhieuNhap);
        scrollPhieuNhap.setBorder(BorderFactory.createTitledBorder(
                "Danh sách phiếu nhập"
        ));

        JScrollPane scrollChiTiet = new JScrollPane(tableChiTiet);
        scrollChiTiet.setBorder(BorderFactory.createTitledBorder(
                "Chi tiết sản phẩm nhập"
        ));

        lblTongTien.setFont(new Font("Arial", Font.BOLD, 20));
        lblTongTien.setForeground(new Color(190, 40, 40));

        JButton btnDong = new JButton("Đóng");

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(lblTongTien, BorderLayout.WEST);
        bottom.add(btnDong, BorderLayout.EAST);

        JSplitPane split = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                scrollPhieuNhap,
                scrollChiTiet
        );

        split.setResizeWeight(0.55);

        main.add(top, BorderLayout.NORTH);
        main.add(split, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);

        setContentPane(main);

        // An cot MaPN
        tablePhieuNhap.getColumnModel().getColumn(0)
                .setMinWidth(0);
        tablePhieuNhap.getColumnModel().getColumn(0)
                .setMaxWidth(0);
        tablePhieuNhap.getColumnModel().getColumn(0)
                .setWidth(0);

        btnTimKiem.addActionListener(e ->
                loadPhieuNhap(txtTimKiem.getText()));

        txtTimKiem.addActionListener(e ->
                loadPhieuNhap(txtTimKiem.getText()));

        btnLamMoi.addActionListener(e -> {
            txtTimKiem.setText("");
            loadPhieuNhap("");
        });

        btnDong.addActionListener(e -> dispose());

        tablePhieuNhap.getSelectionModel()
                .addListSelectionListener(e -> {
                    if (!e.getValueIsAdjusting()
                            && tablePhieuNhap.getSelectedRow() != -1) {
                        hienThiChiTiet();
                    }
                });
    }

    // TAI DANH SACH PHIEU NHAP
    private void loadPhieuNhap(String tuKhoa) {

        modelPhieuNhap.setRowCount(0);
        modelChiTiet.setRowCount(0);
        lblTongTien.setText("Tổng tiền: 0 đ");

        String sql = """
                SELECT
                    pn.MaPN,
                    pn.SoPhieuNhap,
                    ncc.TenNCC,
                    pn.NguoiLap,
                    pn.NgayNhap,
                    COALESCE(SUM(ct.ThanhTien), 0) AS TongTien
                FROM dbo.PhieuNhap pn
                INNER JOIN dbo.NhaCungCap ncc
                    ON pn.MaNCC = ncc.MaNCC
                LEFT JOIN dbo.ChiTietPhieuNhap ct
                    ON pn.MaPN = ct.MaPN
                WHERE pn.SoPhieuNhap LIKE ?
                   OR ncc.TenNCC LIKE ?
                GROUP BY
                    pn.MaPN,
                    pn.SoPhieuNhap,
                    ncc.TenNCC,
                    pn.NguoiLap,
                    pn.NgayNhap
                ORDER BY pn.MaPN DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String key = "%" + tuKhoa.trim() + "%";

            ps.setString(1, key);
            ps.setString(2, key);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    modelPhieuNhap.addRow(new Object[]{
                        rs.getInt("MaPN"),
                        rs.getString("SoPhieuNhap"),
                        rs.getString("TenNCC"),
                        rs.getString("NguoiLap"),
                        rs.getTimestamp("NgayNhap"),
                        dinhDangTien(rs.getBigDecimal("TongTien"))
                    });
                }
            }

            if (tablePhieuNhap.getRowCount() > 0) {
                tablePhieuNhap.setRowSelectionInterval(0, 0);
            }

        } catch (SQLException e) {
            baoLoi(e);
        }
    }

    // HIEN THI CHI TIET PHIEU NHAP
    private void hienThiChiTiet() {

        int row = tablePhieuNhap.convertRowIndexToModel(
                tablePhieuNhap.getSelectedRow()
        );

        int maPN = Integer.parseInt(
                modelPhieuNhap.getValueAt(row, 0).toString()
        );

        modelChiTiet.setRowCount(0);

        String sql = """
                SELECT
                    sp.MaSanPham,
                    sp.TenSP,
                    ct.SoLuong,
                    ct.DonGiaNhap,
                    ct.ThanhTien
                FROM dbo.ChiTietPhieuNhap ct
                INNER JOIN dbo.SanPham sp
                    ON ct.MaSP = sp.MaSP
                WHERE ct.MaPN = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, maPN);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    modelChiTiet.addRow(new Object[]{
                        rs.getString("MaSanPham"),
                        rs.getString("TenSP"),
                        rs.getInt("SoLuong"),
                        dinhDangTien(rs.getBigDecimal("DonGiaNhap")),
                        dinhDangTien(rs.getBigDecimal("ThanhTien"))
                    });
                }
            }

            lblTongTien.setText(
                    "Tổng tiền: " + modelPhieuNhap.getValueAt(row, 5)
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
                new LichSuPhieuNhapForm().setVisible(true)
        );
    }
}
