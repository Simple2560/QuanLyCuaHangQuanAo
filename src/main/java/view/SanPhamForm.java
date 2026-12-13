
package view;

import dao.SanPhamDAO;
import model.SanPham;
import com.mycompany.quanlycuahangquanao.connection.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.List;

public class SanPhamForm extends JFrame {

    private final JTextField txtMaSP = new JTextField();
    private final JTextField txtTenSP = new JTextField();
    private final JTextField txtKichThuoc = new JTextField();
    private final JTextField txtMauSac = new JTextField();
    private final JTextField txtGiaNhap = new JTextField();
    private final JTextField txtGiaBan = new JTextField();
    private final JTextField txtSoLuong = new JTextField();
    private final JTextField txtTimKiem = new JTextField();

    private final JComboBox<LookupItem> cboDanhMuc = new JComboBox<>();
    private final JComboBox<LookupItem> cboNCC = new JComboBox<>();
    private final JCheckBox chkTrangThai = new JCheckBox("Đang kinh doanh", true);

    private final DefaultTableModel tableModel =
            new DefaultTableModel(new String[]{
                "Mã SP", "Mã sản phẩm", "Tên sản phẩm",
                "Danh mục", "Nhà cung cấp", "Kích thước",
                "Màu sắc", "Giá nhập", "Giá bán",
                "Tồn kho", "Trạng thái", "MaDanhMuc", "MaNCC"
            }, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable table = new JTable(tableModel);
    private final SanPhamDAO dao = new SanPhamDAO();

    private int selectedMaSP = 0;

    public SanPhamForm() {
        setTitle("QUẢN LÝ SẢN PHẨM - CỬA HÀNG QUẦN ÁO");
        setSize(1200, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        taoGiaoDien();

        try {
            loadDanhMuc();
            loadNhaCungCap();
            loadSanPham("");
        } catch (SQLException e) {
            baoLoi(e);
        }
    }

    private void taoGiaoDien() {
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("QUẢN LÝ SẢN PHẨM", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(new Color(35, 75, 130));

        JPanel form = new JPanel(new GridLayout(5, 4, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Thông tin sản phẩm"));

        form.add(new JLabel("Mã sản phẩm:"));
        form.add(txtMaSP);

        form.add(new JLabel("Tên sản phẩm:"));
        form.add(txtTenSP);

        form.add(new JLabel("Danh mục:"));
        form.add(cboDanhMuc);

        form.add(new JLabel("Nhà cung cấp:"));
        form.add(cboNCC);

        form.add(new JLabel("Kích thước:"));
        form.add(txtKichThuoc);

        form.add(new JLabel("Màu sắc:"));
        form.add(txtMauSac);

        form.add(new JLabel("Giá nhập:"));
        form.add(txtGiaNhap);

        form.add(new JLabel("Giá bán:"));
        form.add(txtGiaBan);

        form.add(new JLabel("Số lượng tồn:"));
        form.add(txtSoLuong);

        form.add(new JLabel("Trạng thái:"));
        form.add(chkTrangThai);

        JButton btnThem = new JButton("Thêm");
        JButton btnSua = new JButton("Sửa");
        JButton btnXoa = new JButton("Xóa");
        JButton btnLamMoi = new JButton("Làm mới");
        JButton btnTimKiem = new JButton("Tìm kiếm");
        JButton btnHienThi = new JButton("Hiển thị tất cả");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));

        buttons.add(btnThem);
        buttons.add(btnSua);
        buttons.add(btnXoa);
        buttons.add(btnLamMoi);
        buttons.add(btnTimKiem);
        buttons.add(btnHienThi);

        JPanel searchPanel = new JPanel(new BorderLayout(8, 8));
        searchPanel.add(new JLabel("Từ khóa tìm kiếm:"), BorderLayout.WEST);
        searchPanel.add(txtTimKiem, BorderLayout.CENTER);

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.add(title, BorderLayout.NORTH);
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        table.setRowHeight(25);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Danh sách sản phẩm"));

        main.add(top, BorderLayout.NORTH);
        main.add(searchPanel, BorderLayout.CENTER);
        main.add(scroll, BorderLayout.SOUTH);

        // Chinh kich thuoc cac khu vuc
        main.add(top, BorderLayout.NORTH);
        main.add(searchPanel, BorderLayout.CENTER);
        main.add(scroll, BorderLayout.SOUTH);

        setContentPane(main);

        // An hai cot khoa ngoai trong bang
        table.getColumnModel().getColumn(11).setMinWidth(0);
        table.getColumnModel().getColumn(11).setMaxWidth(0);
        table.getColumnModel().getColumn(11).setWidth(0);

        table.getColumnModel().getColumn(12).setMinWidth(0);
        table.getColumnModel().getColumn(12).setMaxWidth(0);
        table.getColumnModel().getColumn(12).setWidth(0);

        btnThem.addActionListener(e -> themSanPham());
        btnSua.addActionListener(e -> suaSanPham());
        btnXoa.addActionListener(e -> xoaSanPham());
        btnLamMoi.addActionListener(e -> lamMoi());
        btnTimKiem.addActionListener(e -> timKiem());
        btnHienThi.addActionListener(e -> hienThiTatCa());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                hienThiThongTin();
            }
        });
    }

    // Lop phu cho ComboBox
    private static class LookupItem {
        int id;
        String name;

        LookupItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private void loadDanhMuc() throws SQLException {
        cboDanhMuc.removeAllItems();
        cboDanhMuc.addItem(new LookupItem(0, "-- Chọn danh mục --"));

        String sql = "SELECT MaDanhMuc, TenDanhMuc "
                   + "FROM dbo.DanhMucSanPham ORDER BY TenDanhMuc";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                cboDanhMuc.addItem(new LookupItem(
                        rs.getInt("MaDanhMuc"),
                        rs.getString("TenDanhMuc")
                ));
            }
        }
    }

    private void loadNhaCungCap() throws SQLException {
        cboNCC.removeAllItems();
        cboNCC.addItem(new LookupItem(0, "-- Không chọn --"));

        String sql = "SELECT MaNCC, TenNCC "
                   + "FROM dbo.NhaCungCap ORDER BY TenNCC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                cboNCC.addItem(new LookupItem(
                        rs.getInt("MaNCC"),
                        rs.getString("TenNCC")
                ));
            }
        }
    }

    private void loadSanPham(String tuKhoa) throws SQLException {
        tableModel.setRowCount(0);

        String sql = """
                SELECT sp.*, dm.TenDanhMuc, ncc.TenNCC
                FROM dbo.SanPham sp
                INNER JOIN dbo.DanhMucSanPham dm
                    ON sp.MaDanhMuc = dm.MaDanhMuc
                LEFT JOIN dbo.NhaCungCap ncc
                    ON sp.MaNCC = ncc.MaNCC
                WHERE sp.MaSanPham LIKE ?
                   OR sp.TenSP LIKE ?
                   OR sp.MauSac LIKE ?
                ORDER BY sp.MaSP DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String key = "%" + tuKhoa.trim() + "%";
            ps.setString(1, key);
            ps.setString(2, key);
            ps.setString(3, key);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                        rs.getInt("MaSP"),
                        rs.getString("MaSanPham"),
                        rs.getString("TenSP"),
                        rs.getString("TenDanhMuc"),
                        rs.getString("TenNCC"),
                        rs.getString("KichThuoc"),
                        rs.getString("MauSac"),
                        rs.getBigDecimal("GiaNhap"),
                        rs.getBigDecimal("GiaBan"),
                        rs.getInt("SoLuongTon"),
                        rs.getBoolean("TrangThai") ? "Đang bán" : "Ngừng bán",
                        rs.getInt("MaDanhMuc"),
                        rs.getObject("MaNCC")
                    });
                }
            }
        }
    }

    private SanPham layThongTinForm() {
        String ma = txtMaSP.getText().trim();
        String ten = txtTenSP.getText().trim();

        if (ma.isEmpty() || ten.isEmpty()) {
            throw new IllegalArgumentException("Mã và tên sản phẩm không được để trống!");
        }

        LookupItem danhMuc = (LookupItem) cboDanhMuc.getSelectedItem();
        LookupItem ncc = (LookupItem) cboNCC.getSelectedItem();

        if (danhMuc == null || danhMuc.id == 0) {
            throw new IllegalArgumentException("Bạn chưa chọn danh mục!");
        }

        BigDecimal giaNhap = new BigDecimal(txtGiaNhap.getText().trim());
        BigDecimal giaBan = new BigDecimal(txtGiaBan.getText().trim());
        int soLuong = Integer.parseInt(txtSoLuong.getText().trim());

        if (giaNhap.compareTo(BigDecimal.ZERO) < 0
                || giaBan.compareTo(BigDecimal.ZERO) < 0
                || soLuong < 0) {
            throw new IllegalArgumentException("Giá và số lượng không được âm!");
        }

        return new SanPham(
                selectedMaSP,
                ma,
                ten,
                danhMuc.id,
                (ncc == null || ncc.id == 0) ? null : ncc.id,
                txtKichThuoc.getText().trim(),
                txtMauSac.getText().trim(),
                giaNhap,
                giaBan,
                soLuong,
                chkTrangThai.isSelected()
        );
    }

    private void themSanPham() {
        try {
            SanPham sp = layThongTinForm();
            sp.setMaSP(0);

            dao.them(sp);

            JOptionPane.showMessageDialog(this, "Thêm sản phẩm thành công!");
            loadSanPham("");
            lamMoi();

        } catch (Exception e) {
            baoLoi(e);
        }
    }

    private void suaSanPham() {
        if (selectedMaSP == 0) {
            JOptionPane.showMessageDialog(this,
                    "Hãy chọn sản phẩm cần sửa!");
            return;
        }

        try {
            SanPham sp = layThongTinForm();
            dao.capNhat(sp);

            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            loadSanPham("");
            lamMoi();

        } catch (Exception e) {
            baoLoi(e);
        }
    }

    private void xoaSanPham() {
        if (selectedMaSP == 0) {
            JOptionPane.showMessageDialog(this,
                    "Hãy chọn sản phẩm cần xóa!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn xóa sản phẩm này?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            dao.xoa(selectedMaSP);

            JOptionPane.showMessageDialog(this, "Xóa thành công!");
            loadSanPham("");
            lamMoi();

        } catch (Exception e) {
            baoLoi(e);
        }
    }

    private void timKiem() {
        try {
            loadSanPham(txtTimKiem.getText());
        } catch (SQLException e) {
            baoLoi(e);
        }
    }

    private void hienThiTatCa() {
        txtTimKiem.setText("");

        try {
            loadSanPham("");
        } catch (SQLException e) {
            baoLoi(e);
        }
    }

    private void hienThiThongTin() {
        int row = table.convertRowIndexToModel(table.getSelectedRow());

        selectedMaSP = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString()
        );

        txtMaSP.setText(tableModel.getValueAt(row, 1).toString());
        txtTenSP.setText(tableModel.getValueAt(row, 2).toString());
        txtKichThuoc.setText(String.valueOf(tableModel.getValueAt(row, 5)));
        txtMauSac.setText(String.valueOf(tableModel.getValueAt(row, 6)));
        txtGiaNhap.setText(String.valueOf(tableModel.getValueAt(row, 7)));
        txtGiaBan.setText(String.valueOf(tableModel.getValueAt(row, 8)));
        txtSoLuong.setText(String.valueOf(tableModel.getValueAt(row, 9)));

        int maDM = Integer.parseInt(
                tableModel.getValueAt(row, 11).toString()
        );

        Object supplierValue = tableModel.getValueAt(row, 12);
        int maNCC = supplierValue == null ? 0 :
                Integer.parseInt(supplierValue.toString());

        chonCombo(cboDanhMuc, maDM);
        chonCombo(cboNCC, maNCC);

        chkTrangThai.setSelected(
                "Đang bán".equals(tableModel.getValueAt(row, 10))
        );
    }

    private void chonCombo(JComboBox<LookupItem> combo, int id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            LookupItem item = combo.getItemAt(i);

            if (item.id == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void lamMoi() {
        selectedMaSP = 0;

        txtMaSP.setText("");
        txtTenSP.setText("");
        txtKichThuoc.setText("");
        txtMauSac.setText("");
        txtGiaNhap.setText("");
        txtGiaBan.setText("");
        txtSoLuong.setText("");
        txtTimKiem.setText("");

        cboDanhMuc.setSelectedIndex(0);
        cboNCC.setSelectedIndex(0);
        chkTrangThai.setSelected(true);

        table.clearSelection();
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
        SwingUtilities.invokeLater(() -> {
            new SanPhamForm().setVisible(true);
        });
    }
}
