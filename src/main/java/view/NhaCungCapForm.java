
package view;

import dao.NhaCungCapDAO;
import model.NhaCungCap;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class NhaCungCapForm extends JFrame {

    private final JTextField txtTenNCC = new JTextField();
    private final JTextField txtSDT = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtDiaChi = new JTextField();
    private final JTextField txtTimKiem = new JTextField();

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{
                        "Mã NCC", "Tên nhà cung cấp",
                        "Số điện thoại", "Email", "Địa chỉ"
                    }, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable table = new JTable(tableModel);
    private final NhaCungCapDAO dao = new NhaCungCapDAO();

    private int selectedMaNCC = 0;

    public NhaCungCapForm() {
        setTitle("QUẢN LÝ NHÀ CUNG CẤP");
        setSize(1050, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        taoGiaoDien();
        loadNhaCungCap("");
    }

    private void taoGiaoDien() {

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel(
                "QUẢN LÝ NHÀ CUNG CẤP",
                SwingConstants.CENTER
        );
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(35, 75, 130));

        // FORM THONG TIN
        JPanel form = new JPanel(new GridLayout(2, 4, 12, 12));
        form.setBorder(BorderFactory.createTitledBorder(
                "Thông tin nhà cung cấp"
        ));

        form.add(new JLabel("Tên nhà cung cấp:"));
        form.add(txtTenNCC);

        form.add(new JLabel("Số điện thoại:"));
        form.add(txtSDT);

        form.add(new JLabel("Email:"));
        form.add(txtEmail);

        form.add(new JLabel("Địa chỉ:"));
        form.add(txtDiaChi);

        // CAC NUT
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
        search.add(new JLabel("Tìm kiếm:"), BorderLayout.WEST);
        search.add(txtTimKiem, BorderLayout.CENTER);

        JPanel searchButtons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        searchButtons.add(btnTimKiem);
        searchButtons.add(btnHienThi);

        search.add(searchButtons, BorderLayout.SOUTH);

        // BANG DU LIEU
        table.setRowHeight(27);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder(
                "Danh sách nhà cung cấp"
        ));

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

        // SU KIEN
        btnThem.addActionListener(e -> themNhaCungCap());
        btnSua.addActionListener(e -> suaNhaCungCap());
        btnXoa.addActionListener(e -> xoaNhaCungCap());
        btnLamMoi.addActionListener(e -> lamMoi());
        btnTimKiem.addActionListener(e -> timKiem());
        btnHienThi.addActionListener(e -> hienThiTatCa());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()
                    && table.getSelectedRow() != -1) {
                hienThiThongTin();
            }
        });
    }

    // TAI DANH SACH NHA CUNG CAP
    private void loadNhaCungCap(String tuKhoa) {
        try {
            List<NhaCungCap> danhSach;

            if (tuKhoa == null || tuKhoa.trim().isEmpty()) {
                danhSach = dao.layTatCa();
            } else {
                danhSach = dao.timKiem(tuKhoa);
            }

            tableModel.setRowCount(0);

            for (NhaCungCap ncc : danhSach) {
                tableModel.addRow(new Object[]{
                    ncc.getMaNCC(),
                    ncc.getTenNCC(),
                    ncc.getSdt(),
                    ncc.getEmail(),
                    ncc.getDiaChi()
                });
            }

        } catch (SQLException e) {
            baoLoi(e);
        }
    }

    // LAY THONG TIN TU FORM
    private NhaCungCap layThongTinForm() {

        String ten = txtTenNCC.getText().trim();

        if (ten.isEmpty()) {
            throw new IllegalArgumentException(
                    "Tên nhà cung cấp không được để trống!"
            );
        }

        return new NhaCungCap(
                selectedMaNCC,
                ten,
                txtSDT.getText().trim(),
                txtEmail.getText().trim(),
                txtDiaChi.getText().trim()
        );
    }

    // THEM
    private void themNhaCungCap() {
        try {
            NhaCungCap ncc = layThongTinForm();

            dao.them(ncc);

            JOptionPane.showMessageDialog(
                    this, "Thêm nhà cung cấp thành công!"
            );

            loadNhaCungCap("");
            lamMoi();

        } catch (Exception e) {
            baoLoi(e);
        }
    }

    // SUA
    private void suaNhaCungCap() {

        if (selectedMaNCC == 0) {
            JOptionPane.showMessageDialog(
                    this, "Vui lòng chọn nhà cung cấp cần sửa!"
            );
            return;
        }

        try {
            NhaCungCap ncc = layThongTinForm();

            dao.capNhat(ncc);

            JOptionPane.showMessageDialog(
                    this, "Cập nhật thành công!"
            );

            loadNhaCungCap("");
            lamMoi();

        } catch (Exception e) {
            baoLoi(e);
        }
    }

    // XOA
    private void xoaNhaCungCap() {

        if (selectedMaNCC == 0) {
            JOptionPane.showMessageDialog(
                    this, "Vui lòng chọn nhà cung cấp cần xóa!"
            );
            return;
        }

        int chon = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn xóa nhà cung cấp này?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );

        if (chon != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            dao.xoa(selectedMaNCC);

            JOptionPane.showMessageDialog(
                    this, "Xóa nhà cung cấp thành công!"
            );

            loadNhaCungCap("");
            lamMoi();

        } catch (Exception e) {
            baoLoi(e);
        }
    }

    // TIM KIEM
    private void timKiem() {
        loadNhaCungCap(txtTimKiem.getText());
    }

    // HIEN THI TAT CA
    private void hienThiTatCa() {
        txtTimKiem.setText("");
        loadNhaCungCap("");
    }

    // CHON DONG TRONG BANG
    private void hienThiThongTin() {

        int row = table.convertRowIndexToModel(
                table.getSelectedRow()
        );

        selectedMaNCC = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString()
        );

        txtTenNCC.setText(textValue(row, 1));
        txtSDT.setText(textValue(row, 2));
        txtEmail.setText(textValue(row, 3));
        txtDiaChi.setText(textValue(row, 4));
    }

    private String textValue(int row, int column) {
        Object value = tableModel.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    // LAM MOI
    private void lamMoi() {
        selectedMaNCC = 0;

        txtTenNCC.setText("");
        txtSDT.setText("");
        txtEmail.setText("");
        txtDiaChi.setText("");
        txtTimKiem.setText("");

        table.clearSelection();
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
            new NhaCungCapForm().setVisible(true);
        });
    }
}
