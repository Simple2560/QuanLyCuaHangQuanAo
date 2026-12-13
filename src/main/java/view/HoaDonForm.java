
package view;

import com.mycompany.quanlycuahangquanao.connection.DatabaseConnection;
import dao.HoaDonDAO;
import model.HoaDon;
import model.ChiTietHoaDon;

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

public class HoaDonForm extends JFrame {

    private final JComboBox<KhachHangItem> cboKhachHang = new JComboBox<>();
    private final JComboBox<SanPhamItem> cboSanPham = new JComboBox<>();
    private final JComboBox<String> cboThanhToan =
            new JComboBox<>(new String[]{"Tiền mặt", "Chuyển khoản"});

    private final JTextField txtNguoiLap = new JTextField("Nhân viên");
    private final JTextField txtSoLuong = new JTextField("1");
    private final JTextField txtGhiChu = new JTextField();

    private final JLabel lblTongTien =
            new JLabel("Tổng tiền: 0 đ");

    private final DefaultTableModel tableModel =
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

    private final JTable table = new JTable(tableModel);

    private final List<ChiTietHoaDon> gioHang = new ArrayList<>();

    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();

    public HoaDonForm() {

        setTitle("LẬP HÓA ĐƠN BÁN HÀNG");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        taoGiaoDien();
        napDuLieu();
    }

    // LOP KHACH HANG CHO COMBOBOX
    private static class KhachHangItem {

        int maKH;
        String hoTen;

        KhachHangItem(int maKH, String hoTen) {
            this.maKH = maKH;
            this.hoTen = hoTen;
        }

        @Override
        public String toString() {
            return hoTen;
        }
    }

    // LOP SAN PHAM CHO COMBOBOX
    private static class SanPhamItem {

        int maSP;
        String maSanPham;
        String tenSP;
        BigDecimal giaBan;
        int soLuongTon;

        SanPhamItem(int maSP, String maSanPham,
                    String tenSP, BigDecimal giaBan,
                    int soLuongTon) {

            this.maSP = maSP;
            this.maSanPham = maSanPham;
            this.tenSP = tenSP;
            this.giaBan = giaBan;
            this.soLuongTon = soLuongTon;
        }

        @Override
        public String toString() {
            return maSanPham + " - " + tenSP
                    + " | Giá: " + dinhDangTien(giaBan)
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
                "LẬP HÓA ĐƠN BÁN HÀNG",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(35, 75, 130));

        // THONG TIN HOA DON
        JPanel thongTin = new JPanel(new GridLayout(2, 4, 10, 10));

        thongTin.setBorder(BorderFactory.createTitledBorder(
                "Thông tin hóa đơn"
        ));

        thongTin.add(new JLabel("Khách hàng:"));
        thongTin.add(cboKhachHang);

        thongTin.add(new JLabel("Người lập:"));
        thongTin.add(txtNguoiLap);

        thongTin.add(new JLabel("Thanh toán:"));
        thongTin.add(cboThanhToan);

        thongTin.add(new JLabel("Ghi chú:"));
        thongTin.add(txtGhiChu);

        // CHON SAN PHAM
        JPanel chonSP = new JPanel(new FlowLayout(FlowLayout.LEFT));

        chonSP.setBorder(BorderFactory.createTitledBorder(
                "Chọn sản phẩm bán"
        ));

        JButton btnThemSP = new JButton("Thêm vào giỏ");

        cboSanPham.setPreferredSize(new Dimension(420, 30));
        txtSoLuong.setPreferredSize(new Dimension(70, 30));

        chonSP.add(new JLabel("Sản phẩm:"));
        chonSP.add(cboSanPham);

        chonSP.add(new JLabel("Số lượng:"));
        chonSP.add(txtSoLuong);

        chonSP.add(btnThemSP);

        // PHAN DAU
        JPanel top = new JPanel(new BorderLayout(8, 8));

        top.add(title, BorderLayout.NORTH);
        top.add(thongTin, BorderLayout.CENTER);
        top.add(chonSP, BorderLayout.SOUTH);

        // BANG GIO HANG
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(table);

        scroll.setBorder(BorderFactory.createTitledBorder(
                "Chi tiết hóa đơn"
        ));

        // CAC NUT
        JButton btnXoaSP = new JButton("Xóa sản phẩm");
        JButton btnLamTrong = new JButton("Làm trống giỏ");
        JButton btnLapHoaDon = new JButton("Lập hóa đơn");
        JButton btnDong = new JButton("Đóng");

        lblTongTien.setFont(new Font("Arial", Font.BOLD, 21));
        lblTongTien.setForeground(new Color(190, 40, 40));

        JPanel bottom = new JPanel(new BorderLayout());

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 8)
        );

        buttons.add(btnXoaSP);
        buttons.add(btnLamTrong);
        buttons.add(btnLapHoaDon);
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

        btnLamTrong.addActionListener(e -> lamTrongGio());

        btnLapHoaDon.addActionListener(e -> lapHoaDon());

        btnDong.addActionListener(e -> dispose());
    }

    // NAP DU LIEU BAN DAU
    private void napDuLieu() {

        try {
            loadKhachHang();
            loadSanPham();
        } catch (SQLException e) {
            baoLoi(e);
        }
    }

    // TAI KHACH HANG
    private void loadKhachHang() throws SQLException {

        cboKhachHang.removeAllItems();

        cboKhachHang.addItem(
                new KhachHangItem(0, "-- Khách lẻ --")
        );

        String sql = """
                SELECT MaKH, HoTen
                FROM dbo.KhachHang
                ORDER BY HoTen
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                cboKhachHang.addItem(
                        new KhachHangItem(
                                rs.getInt("MaKH"),
                                rs.getString("HoTen")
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
                       GiaBan, SoLuongTon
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
                                rs.getBigDecimal("GiaBan"),
                                rs.getInt("SoLuongTon")
                        )
                );
            }
        }
    }

    // THEM SAN PHAM VAO GIO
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

            if (soLuong <= 0) {
                throw new IllegalArgumentException(
                        "Số lượng phải lớn hơn 0!"
                );
            }

            if (soLuong > sp.soLuongTon) {
                throw new IllegalArgumentException(
                        "Số lượng tồn kho không đủ!"
                );
            }

            // KIEM TRA SAN PHAM DA CO TRONG GIO CHUA
            for (ChiTietHoaDon ct : gioHang) {

                if (ct.getMaSP() == sp.maSP) {

                    int tongSL = ct.getSoLuong() + soLuong;

                    if (tongSL > sp.soLuongTon) {
                        throw new IllegalArgumentException(
                                "Tổng số lượng vượt quá tồn kho!"
                        );
                    }

                    ct.setSoLuong(tongSL);

                    hienThiGioHang();
                    txtSoLuong.setText("1");
                    return;
                }
            }

            ChiTietHoaDon ct = new ChiTietHoaDon(
                    sp.maSP,
                    sp.maSanPham,
                    sp.tenSP,
                    soLuong,
                    sp.giaBan
            );

            gioHang.add(ct);

            hienThiGioHang();

            txtSoLuong.setText("1");

        } catch (NumberFormatException e) {
            baoLoi(new IllegalArgumentException(
                    "Số lượng phải là số nguyên!"
            ));
        } catch (Exception e) {
            baoLoi(e);
        }
    }

    // HIEN THI GIO HANG
    private void hienThiGioHang() {

        tableModel.setRowCount(0);

        BigDecimal tongTien = BigDecimal.ZERO;

        for (ChiTietHoaDon ct : gioHang) {

            BigDecimal thanhTien = ct.getThanhTien();

            tongTien = tongTien.add(thanhTien);

            tableModel.addRow(new Object[]{
                ct.getMaSanPham(),
                ct.getTenSP(),
                ct.getSoLuong(),
                dinhDangTien(ct.getDonGia()),
                dinhDangTien(thanhTien)
            });
        }

        lblTongTien.setText(
                "Tổng tiền: " + dinhDangTien(tongTien)
        );
    }

    // XOA SAN PHAM KHOI GIO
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

    // LAM TRONG GIO HANG
    private void lamTrongGio() {

        gioHang.clear();

        hienThiGioHang();
    }

    // LAP HOA DON
    private void lapHoaDon() {

        if (gioHang.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Giỏ hàng chưa có sản phẩm!"
            );
            return;
        }

        String nguoiLap = txtNguoiLap.getText().trim();

        if (nguoiLap.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Bạn chưa nhập người lập hóa đơn!"
            );
            return;
        }

        int xacNhan = JOptionPane.showConfirmDialog(
                this,
                "Bạn xác nhận lập hóa đơn này?\n"
                + lblTongTien.getText(),
                "Xác nhận thanh toán",
                JOptionPane.YES_NO_OPTION
        );

        if (xacNhan != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            KhachHangItem kh =
                    (KhachHangItem) cboKhachHang.getSelectedItem();

            Integer maKH = (kh == null || kh.maKH == 0)
                    ? null : kh.maKH;

            String soHoaDon = "HD" +
                    LocalDateTime.now().format(
                            DateTimeFormatter.ofPattern(
                                    "yyyyMMddHHmmssSSS"
                            )
                    );

            HoaDon hd = new HoaDon(
                    0,
                    soHoaDon,
                    maKH,
                    nguoiLap,
                    LocalDateTime.now(),
                    cboThanhToan.getSelectedItem().toString(),
                    txtGhiChu.getText().trim()
            );

            int maHD = hoaDonDAO.taoHoaDon(
                    hd,
                    new ArrayList<>(gioHang)
            );

            JOptionPane.showMessageDialog(
                    this,
                    "LẬP HÓA ĐƠN THÀNH CÔNG!\n"
                    + "Mã hóa đơn: " + maHD + "\n"
                    + "Số hóa đơn: " + soHoaDon + "\n"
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
            new HoaDonForm().setVisible(true);
        });
    }
}
