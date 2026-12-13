
package view;

import dao.DanhMucDAO;
import model.DanhMucSanPham;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class DanhMucForm extends JFrame {

    private final JTextField txtTenDanhMuc = new JTextField();
    private final JTextField txtMoTa = new JTextField();
    private final JTextField txtTimKiem = new JTextField();

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{"Mã danh mục", "Tên danh mục", "Mô tả"}, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(tableModel);
    private final DanhMucDAO dao = new DanhMucDAO();

    private int selectedMaDM = 0;

    public DanhMucForm() {
        setTitle("QUẢN LÝ DANH MỤC SẢN PHẨM");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        taoGiaoDien();
        loadDanhMuc("");
    }

    private void taoGiaoDien() {

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel(
                "QUẢN LÝ DANH MỤC SẢN PHẨM",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(new Color(35, 75, 130));

        // FORM THONG TIN
        JPanel form = new JPanel(new GridLayout(2, 2, 12, 12));

        form.setBorder(BorderFactory.createTitledBorder(
                "Thông tin danh mục"
        ));

        form.add(new JLabel("Tên danh mục:"));
        form.add(txtTenDanhMuc);

        form.add(new JLabel("Mô tả:"));
        form.add(txtMoTa);

        // CAC NUT CHUC NANG
        JButton btnThem = new JButton("Thêm");
        JButton btnSua = new JButton("Sửa");
        JButton btnXoa = new JButton("Xóa");
        JButton btnLamMoi = new JButton("Làm mới");
        JButton btnTimKiem = new JButton("Tìm kiếm");
        JButton btnHienThi = new JButton("Hiển thị tất cả");

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 8)
        );

        buttons.add(btnThem);
        buttons.add(btnSua);
        buttons.add(btnXoa);
        buttons.add(btnLamMoi);

        // TIM KIEM
        JPanel search = new JPanel(new BorderLayout(10, 8));

        search.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

        search.add(
                new JLabel("Tìm kiếm danh mục:"),
                BorderLayout.WEST
        );

        search.add(txtTimKiem, BorderLayout.CENTER);

        JPanel searchButtons = new JPanel(new FlowLayout());
        searchButtons.add(btnTimKiem);
        searchButtons.add(btnHienThi);

        search.add(searchButtons, BorderLayout.SOUTH);

        // BANG DU LIEU
        table.setRowHeight(27);
        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
        table.setAutoCreateRowSorter(true);

        JScrollPane scroll = new JScrollPane(table);

        scroll.setBorder(BorderFactory.createTitledBorder(
                "Danh sách danh mục"
        ));

        // GHEP GIAO DIEN
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        top.add(title);
        top.add(Box.createVerticalStrut(15));
        top.add(form);
        top.add(buttons);
        top.add(search);

        main.add(top, BorderLayout.NORTH);
        main.add(scroll, BorderLayout.CENTER);

        setContentPane(main);

        // SU KIEN CAC NUT
        btnThem.addActionListener(e -> themDanhMuc());
        btnSua.addActionListener(e -> suaDanhMuc());
        btnXoa.addActionListener(e -> xoaDanhMuc());
        btnLamMoi.addActionListener(e -> lamMoi());
        btnTimKiem.addActionListener(e -> timKiem());
        btnHienThi.addActionListener(e -> hienThiTatCa());

        // CHON DONG TRONG BANG
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()
                    && table.getSelectedRow() != -1) {
                hienThiThongTin();
            }
        });
    }

    // TAI DANH SACH DANH MUC
    private void loadDanhMuc(String tuKhoa) {

        try {

            List<DanhMucSanPham> danhSach;

            if (tuKhoa == null || tuKhoa.trim().isEmpty()) {
                danhSach = dao.layTatCa();
            } else {
                danhSach = dao.timKiem(tuKhoa);
            }

            tableModel.setRowCount(0);

            for (DanhMucSanPham dm : danhSach) {

                tableModel.addRow(new Object[]{
                    dm.getMaDanhMuc(),
                    dm.getTenDanhMuc(),
                    dm.getMoTa()
                });
            }

        } catch (SQLException e) {
            baoLoi(e);
        }
    }

    // LAY THONG TIN TU FORM
    private DanhMucSanPham layThongTinForm() {

        String ten = txtTenDanhMuc.getText().trim();
        String moTa = txtMoTa.getText().trim();

        if (ten.isEmpty()) {
            throw new IllegalArgumentException(
                    "Tên danh mục không được để trống!"
            );
        }

        return new DanhMucSanPham(
                selectedMaDM,
                ten,
                moTa
        );
    }

    // THEM DANH MUC
    private void themDanhMuc() {

        try {

            DanhMucSanPham dm = layThongTinForm();

            dao.them(dm);

            JOptionPane.showMessageDialog(
                    this,
                    "Thêm danh mục thành công!"
            );

            loadDanhMuc("");
            lamMoi();

        } catch (Exception e) {
            baoLoi(e);
        }
    }

    // SUA DANH MUC
    private void suaDanhMuc() {

        if (selectedMaDM == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn danh mục cần sửa!"
            );
            return;
        }

        try {

            DanhMucSanPham dm = layThongTinForm();

            dao.capNhat(dm);

            JOptionPane.showMessageDialog(
                    this,
                    "Cập nhật danh mục thành công!"
            );

            loadDanhMuc("");
            lamMoi();

        } catch (Exception e) {
            baoLoi(e);
        }
    }

    // XOA DANH MUC
    private void xoaDanhMuc() {

        if (selectedMaDM == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn danh mục cần xóa!"
            );
            return;
        }

        int chon = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn xóa danh mục này?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );

        if (chon != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            dao.xoa(selectedMaDM);

            JOptionPane.showMessageDialog(
                    this,
                    "Xóa danh mục thành công!"
            );

            loadDanhMuc("");
            lamMoi();

        } catch (Exception e) {
            baoLoi(e);
        }
    }

    // TIM KIEM
    private void timKiem() {
        loadDanhMuc(txtTimKiem.getText());
    }

    // HIEN THI TAT CA
    private void hienThiTatCa() {
        txtTimKiem.setText("");
        loadDanhMuc("");
    }

    // HIEN THI THONG TIN KHI CHON DONG
    private void hienThiThongTin() {

        int row = table.convertRowIndexToModel(
                table.getSelectedRow()
        );

        selectedMaDM = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString()
        );

        txtTenDanhMuc.setText(
                tableModel.getValueAt(row, 1).toString()
        );

        Object moTa = tableModel.getValueAt(row, 2);

        txtMoTa.setText(
                moTa == null ? "" : moTa.toString()
        );
    }

    // LAM MOI FORM
    private void lamMoi() {

        selectedMaDM = 0;

        txtTenDanhMuc.setText("");
        txtMoTa.setText("");
        txtTimKiem.setText("");

        table.clearSelection();
    }

    // THONG BAO LOI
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
            new DanhMucForm().setVisible(true);
        });
    }
}
