
package view;

import com.mycompany.quanlycuahangquanao.connection.DatabaseConnection;
import dao.PhieuNhapDAO;
import model.PhieuNhap;
import model.ChiTietPhieuNhap;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PhieuNhapForm extends JFrame {

    private final JComboBox<NhaCungCapItem> cboNCC = new JComboBox<>();
    private final JComboBox<SanPhamItem> cboSanPham = new JComboBox<>();

    private final JTextField txtNguoiLap = new JTextField("Nhân viên");
    private final JTextField txtSoLuong = new JTextField("1");
    private final JTextField txtGiaNhap = new JTextField();
    private final JTextField txtGhiChu = new JTextField();

    private final JLabel lblTongTien =
            new JLabel("Tổng tiền: 0 đ");

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{
                        "Mã SP", "Tên sản phẩm",
                        "Số lượng", "Đơn giá nhập", "Thành tiền"
                    }, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable table = new JTable(tableModel);

    private final List<ChiTietPhieuNhap> gioHang = new ArrayList<>();

    private final PhieuNhapDAO dao = new PhieuNhapDAO();

    public PhieuNhapForm() {

        setTitle("LẬP PHIẾU NHẬP HÀNG");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        taoGiaoDien();
        napDuLieu();
    }

    // LOP NHA CUNG CAP
    private static class NhaCungCapItem {

        int maNCC;
        String tenNCC;

        NhaCungCapItem(int maNCC, String tenNCC) {
            this.maNCC = maNCC;
            this.tenNCC = tenNCC;
        }

        @Override
        public String toString() {
            return tenNCC;
        }
    }

    // LOP SAN PHAM
    private static class SanPhamItem {

        int maSP;
        String maSanPham;
        String tenSP;
        BigDecimal giaNhap;
        int soLuongTon;

        SanPhamItem(int maSP, String maSanPham,
                    String tenSP, BigDecimal giaNhap,
                    int soLuongTon) {

            this.maSP = maSP;
            this.maSanPham = maSanPham;
            this.tenSP = tenSP;
            this.giaNhap = giaNhap;
            this.soLuongTon = soLuongTon;
        }

        @Override
        public String toString() {
            return maSanPham + " - " + tenSP
                    + " | Tồn: " + soLuongTon;
        }
    }

    // TAO GIAO DIEN
    private void taoGiaoDien() {

        JPanel main = new JPanel(new BorderLayout(10, 10));

        main.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel title = new JLabel(
                "LẬP PHIẾU NHẬP HÀNG",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(35, 75, 130));

        // THONG TIN PHIEU NHAP
        JPanel thongTin = new JPanel(new GridLayout(2, 4, 10, 10));

        thongTin.setBorder(BorderFactory.createTitledBorder(
                "Thông tin phiếu nhập"
        ));

        thongTin.add(new JLabel("Nhà cung cấp:"));
        thongTin.add(cboNCC);

        thongTin.add(new JLabel("Người lập:"));
        thongTin.add(txtNguoiLap);

        thongTin.add(new JLabel("Ghi chú:"));
        thongTin.add(txtGhiChu);

        thongTin.add(new JLabel(""));
        thongTin.add(new JLabel(""));

        // CHON SAN PHAM
        JPanel chonSP = new JPanel(new FlowLayout(FlowLayout.LEFT));

        chonSP.setBorder(BorderFactory.createTitledBorder(
                "Thông tin sản phẩm nhập"
        ));

        JButton btnThemSP = new JButton("Thêm vào phiếu");

        cboSanPham.setPreferredSize(new Dimension(350, 30));
        txtSoLuong.setPreferredSize(new Dimension(70, 30));
        txtGiaNhap.setPreferredSize(new Dimension(110, 30));

        chonSP.add(new JLabel("Sản phẩm:"));
        chonSP.add(cboSanPham);

        chonSP.add(new JLabel("Số lượng:"));
        chonSP.add(txtSoLuong);

        chonSP.add(new JLabel("Giá nhập:"));
        chonSP.add(txtGiaNhap);

        chonSP.add(btnThemSP);

        // PHAN DAU
        JPanel top = new JPanel(new BorderLayout(8, 8));

        top.add(title, BorderLayout.NORTH);
        top.add(thongTin, BorderLayout.CENTER);
        top.add(chonSP, BorderLayout.SOUTH);

        // BANG CHI TIET
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(table);

        scroll.setBorder(BorderFactory.createTitledBorder(
                "Chi tiết phiếu nhập"
        ));

        // CAC NUT
        JButton btnXoaSP = new JButton("Xóa sản phẩm");
        JButton btnLamTrong = new JButton("Làm trống phiếu");
        JButton btnLuuPhieu = new JButton("Lưu phiếu nhập");
        JButton btnDong = new JButton("Đóng");

        lblTongTien.setFont(new Font("Arial", Font.BOLD, 21));
        lblTongTien.setForeground(new Color(190, 40, 40));

        JPanel bottom = new JPanel(new BorderLayout());

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 8)
        );

        buttons.add(btnXoaSP);
        buttons.add(btnLamTrong);
        buttons.add(btnLuuPhieu);
        buttons.add(btnDong);

        bottom.add(lblTongTien, BorderLayout.WEST);
        bottom.add(buttons, BorderLayout.SOUTH);

        main.add(top, BorderLayout.NORTH);
        main.add(scroll, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);

        setContentPane(main);

        // SU KIEN
        btnThemSP.addActionListener(e -> themSanPham());

        btnXoaSP.addActionListener(e -> xoaSanPham());

        btnLamTrong.addActionListener(e -> lamTrongPhieu());

        btnLuuPhieu.addActionListener(e -> luuPhieuNhap());

        btnDong.addActionListener(e -> dispose());

        cboSanPham.addActionListener(e -> capNhatGiaNhapMacDinh());
    }

    // NAP DU LIEU
    private void napDuLieu() {
        try {
            loadNhaCungCap();
            loadSanPham();
            capNhatGiaNhapMacDinh();
        } catch (SQLException e) {
            baoLoi(e);
        }
    }

    // TAI NHA CUNG CAP
    private void loadNhaCungCap() throws SQLException {

        cboNCC.removeAllItems();

        String sql = """
                SELECT MaNCC, TenNCC
                FROM dbo.NhaCungCap
                ORDER BY TenNCC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                cboNCC.addItem(
                        new NhaCungCapItem(
                                rs.getInt("MaNCC"),
                                rs.getString("TenNCC")
                        )
                );
            }
        }
    }

    // TAI SAN PHAM
    private void loadSanPham() throws SQLException {

        cboSanPham.removeAllItems();

        String sql = """
                SELECT MaSP, MaSanPham, TenSP,
                       GiaNhap, SoLuongTon
                FROM dbo.SanPham
                WHERE TrangThai = 1
                ORDER BY TenSP
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                cboSanPham.addItem(
                        new SanPhamItem(
                                rs.getInt("MaSP"),
                                rs.getString("MaSanPham"),
                                rs.getString("TenSP"),
                                rs.getBigDecimal("GiaNhap"),
                                rs.getInt("SoLuongTon")
                        )
                );
            }
        }
    }

    // CAP NHAT GIA NHAP MAC DINH
    private void capNhatGiaNhapMacDinh() {

        SanPhamItem sp =
                (SanPhamItem) cboSanPham.getSelectedItem();

        if (sp != null && sp.giaNhap != null) {
            txtGiaNhap.setText(sp.giaNhap.toPlainString());
        } else {
            txtGiaNhap.setText("0");
        }
    }

    // THEM SAN PHAM VAO PHIEU
    private void themSanPham() {

        SanPhamItem sp =
                (SanPhamItem) cboSanPham.getSelectedItem();

        if (sp == null) {
            JOptionPane.showMessageDialog(
                    this, "Không có sản phẩm để chọn!"
            );
            return;
        }

        try {

            int soLuong = Integer.parseInt(
                    txtSoLuong.getText().trim()
            );

            BigDecimal giaNhap = new BigDecimal(
                    txtGiaNhap.getText().trim()
            );

            if (soLuong <= 0) {
                throw new IllegalArgumentException(
                        "Số lượng nhập phải lớn hơn 0!"
                );
            }

            if (giaNhap.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                        "Giá nhập không được âm!"
                );
            }

            ChiTietPhieuNhap ct = new ChiTietPhieuNhap(
                    sp.maSP,
                    sp.maSanPham,
                    sp.tenSP,
                    soLuong,
                    giaNhap
            );

            gioHang.add(ct);

            hienThiGioHang();

            txtSoLuong.setText("1");

        } catch (NumberFormatException e) {
            baoLoi(new IllegalArgumentException(
                    "Số lượng phải là số nguyên và giá nhập phải là số hợp lệ!"
            ));
        } catch (Exception e) {
            baoLoi(e);
        }
    }

    // HIEN THI GIO HANG
    private void hienThiGioHang() {

        tableModel.setRowCount(0);

        BigDecimal tongTien = BigDecimal.ZERO;

        for (ChiTietPhieuNhap ct : gioHang) {

            BigDecimal thanhTien = ct.getThanhTien();

            tongTien = tongTien.add(thanhTien);

            tableModel.addRow(new Object[]{
                ct.getMaSanPham(),
                ct.getTenSP(),
                ct.getSoLuong(),
                dinhDangTien(ct.getDonGiaNhap()),
                dinhDangTien(thanhTien)
            });
        }

        lblTongTien.setText(
                "Tổng tiền: " + dinhDangTien(tongTien)
        );
    }

    // XOA SAN PHAM
    private void xoaSanPham() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this, "Hãy chọn sản phẩm cần xóa!"
            );
            return;
        }

        int modelRow = table.convertRowIndexToModel(row);

        gioHang.remove(modelRow);

        hienThiGioHang();
    }

    // LAM TRONG PHIEU
    private void lamTrongPhieu() {

        gioHang.clear();

        hienThiGioHang();
    }

    // LUU PHIEU NHAP
    private void luuPhieuNhap() {

        if (gioHang.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Phiếu nhập chưa có sản phẩm!"
            );
            return;
        }

        NhaCungCapItem ncc =
                (NhaCungCapItem) cboNCC.getSelectedItem();

        if (ncc == null) {
            JOptionPane.showMessageDialog(
                    this, "Bạn chưa có nhà cung cấp!"
            );
            return;
        }

        String nguoiLap = txtNguoiLap.getText().trim();

        if (nguoiLap.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Bạn chưa nhập tên người lập!"
            );
            return;
        }

        int xacNhan = JOptionPane.showConfirmDialog(
                this,
                "Bạn xác nhận lưu phiếu nhập này?\n"
                + lblTongTien.getText(),
                "Xác nhận nhập hàng",
                JOptionPane.YES_NO_OPTION
        );

        if (xacNhan != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            String soPhieu = "PN" +
                    LocalDateTime.now().format(
                            DateTimeFormatter.ofPattern(
                                    "yyyyMMddHHmmssSSS"
                            )
                    );

            PhieuNhap pn = new PhieuNhap(
                    0,
                    soPhieu,
                    ncc.maNCC,
                    nguoiLap,
                    LocalDateTime.now(),
                    txtGhiChu.getText().trim()
            );

            int maPN = dao.taoPhieuNhap(
                    pn,
                    new ArrayList<>(gioHang)
            );

            JOptionPane.showMessageDialog(
                    this,
                    "NHẬP HÀNG THÀNH CÔNG!\n"
                    + "Mã phiếu nhập: " + maPN + "\n"
                    + "Số phiếu: " + soPhieu + "\n"
                    + lblTongTien.getText()
            );

            gioHang.clear();
            hienThiGioHang();

            txtGhiChu.setText("");
            txtSoLuong.setText("1");

            loadSanPham();

        } catch (Exception e) {
            baoLoi(e);
        }
    }

    // DINH DANG TIEN
    private static String dinhDangTien(BigDecimal tien) {

        NumberFormat nf = NumberFormat.getNumberInstance(
                new Locale("vi", "VN")
        );

        nf.setMaximumFractionDigits(0);

        return nf.format(tien) + " đ";
    }

    // BAO LOI
    private void baoLoi(Exception e) {

        JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Thông báo lỗi",
                JOptionPane.ERROR_MESSAGE
        );
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new PhieuNhapForm().setVisible(true);
        });
    }
}
