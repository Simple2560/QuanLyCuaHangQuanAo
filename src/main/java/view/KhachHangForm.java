
package view;

import dao.KhachHangDAO;
import model.KhachHang;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class KhachHangForm extends JFrame {

    private final JTextField txtHoTen = new JTextField();
    private final JTextField txtSDT = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtDiaChi = new JTextField();
    private final JTextField txtTimKiem = new JTextField();

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{"Mã KH", "Họ tên", "Số điện thoại",
                        "Email", "Địa chỉ"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(tableModel);
    private final KhachHangDAO dao = new KhachHangDAO();

    private int selectedMaKH = 0;

    public KhachHangForm() {
        setTitle("QUẢN LÝ KHÁCH HÀNG");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        taoGiaoDien();
        loadKhachHang("");
    }

    private void taoGiaoDien() {

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // TIEU DE
        JLabel title = new JLabel(
                "QUẢN LÝ KHÁCH HÀNG",
                SwingConstants.CENTER
        );
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(35, 75, 130));

        // FORM NHAP THONG TIN
        JPanel form = new JPanel(new GridLayout(2, 4, 12, 12));
        form.setBorder(BorderFactory.createTitledBorder(
                "Thông tin khách hàng"
        ));

        form.add(new JLabel("Họ và tên:"));
        form.add(txtHoTen);

        form.add(new JLabel("Số điện thoại:"));
        form.add(txtSDT);

        form.add(new JLabel("Email:"));
        form.add(txtEmail);

        form.add(new JLabel("Địa chỉ:"));
        form.add(txtDiaChi);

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
        search.add(new JLabel("Tìm khách hàng:"), BorderLayout.WEST);
        search.add(txtTimKiem, BorderLayout.CENTER);
        search.add(btnTimKiem, BorderLayout.EAST);
        search.add(btnHienThi, BorderLayout.SOUTH);

        // BANG DU LIEU
        table.setRowHeight(27);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder(
                "Danh sách khách hàng"
        ));

        // KET HOP GIAO DIEN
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

        // SU KIEN NUT
        btnThem.addActionListener(e -> themKhachHang());
        btnSua.addActionListener(e -> suaKhachHang());
        btnXoa.addActionListener(e -> xoaKhachHang());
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

    // TAI DANH SACH KHACH HANG
    private void loadKhachHang(String tuKhoa) {
        try {
            List<KhachHang> danhSach;

            if (tuKhoa == null || tuKhoa.trim().isEmpty()) {
                danhSach = dao.layTatCa();
            } else {
                danhSach = dao.timKiem(tuKhoa);
            }

            tableModel.setRowCount(0);

            for (KhachHang kh : danhSach) {
                tableModel.addRow(new Object[]{
                    kh.getMaKH(),
                    kh.getHoTen(),
                    kh.getSdt(),
                    kh.getEmail(),
                    kh.getDiaChi()
                });
            }

        } catch (SQLException e) {
            baoLoi(e);
        }
    }

    // LAY THONG TIN TU FORM
    private KhachHang layThongTinForm() {

        String hoTen = txtHoTen.getText().trim();

        if (hoTen.isEmpty()) {
            throw new IllegalArgumentException(
                    "Họ tên khách hàng không được để trống!"
            );
        }

        return new KhachHang(
                selectedMaKH,
                hoTen,
                txtSDT.getText().trim(),
                txtEmail.getText().trim(),
                txtDiaChi.getText().trim()
        );
    }

    // THEM KHACH HANG
    private void themKhachHang() {
        try {
            KhachHang kh = layThongTinForm();

            dao.them(kh);

            JOptionPane.showMessageDialog(
                    this, "Thêm khách hàng thành công!"
            );

            loadKhachHang("");
            lamMoi();

        } catch (Exception e) {
            baoLoi(e);
        }
    }

    // SUA KHACH HANG
    private void suaKhachHang() {

        if (selectedMaKH == 0) {
            JOptionPane.showMessageDialog(
                    this, "Vui lòng chọn khách hàng cần sửa!"
            );
            return;
        }

        try {
            KhachHang kh = layThongTinForm();

            dao.capNhat(kh);

            JOptionPane.showMessageDialog(
                    this, "Cập nhật khách hàng thành công!"
            );

            loadKhachHang("");
            lamMoi();

        } catch (Exception e) {
            baoLoi(e);
        }
    }

    // XOA KHACH HANG
    private void xoaKhachHang() {

        if (selectedMaKH == 0) {
            JOptionPane.showMessageDialog(
                    this, "Vui lòng chọn khách hàng cần xóa!"
            );
            return;
        }

        int chon = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa khách hàng này?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );

        if (chon != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            dao.xoa(selectedMaKH);

            JOptionPane.showMessageDialog(
                    this, "Xóa khách hàng thành công!"
            );

            loadKhachHang("");
            lamMoi();

        } catch (Exception e) {
            baoLoi(e);
        }
    }

    // TIM KIEM
    private void timKiem() {
        loadKhachHang(txtTimKiem.getText());
    }

    // HIEN THI TAT CA
    private void hienThiTatCa() {
        txtTimKiem.setText("");
        loadKhachHang("");
    }

    // HIEN THI THONG TIN KHI CHON KHACH HANG
    private void hienThiThongTin() {

        int row = table.convertRowIndexToModel(
                table.getSelectedRow()
        );

        selectedMaKH = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString()
        );

        txtHoTen.setText(textValue(row, 1));
        txtSDT.setText(textValue(row, 2));
        txtEmail.setText(textValue(row, 3));
        txtDiaChi.setText(textValue(row, 4));
    }

    private String textValue(int row, int column) {
        Object value = tableModel.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    // LAM MOI FORM
    private void lamMoi() {
        selectedMaKH = 0;

        txtHoTen.setText("");
        txtSDT.setText("");
        txtEmail.setText("");
        txtDiaChi.setText("");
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
            new KhachHangForm().setVisible(true);
        });
    }
}
