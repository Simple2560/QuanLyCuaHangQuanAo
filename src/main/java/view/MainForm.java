
package view;

import javax.swing.*;
import java.awt.*;

public class MainForm extends JFrame {

    private String vaiTro;
    private String tenDangNhap;

    private final Color xanhDam = new Color(32, 55, 90);
    private final Color xanhNhat = new Color(238, 244, 250);

    public MainForm(String vaiTro, String tenDangNhap) {
        this.vaiTro = vaiTro;
        this.tenDangNhap = tenDangNhap;

        setTitle("QUẢN LÝ CỬA HÀNG QUẦN ÁO - " + vaiTro);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        taoGiaoDien();
    }

    private void taoGiaoDien() {

        JPanel main = new JPanel(new BorderLayout());

        // MENU BEN TRAI
        JPanel menu = new JPanel();
        menu.setBackground(xanhDam);
        menu.setPreferredSize(new Dimension(240, 700));
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("FASHION STORE");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Arial", Font.BOLD, 22));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("QUẢN LÝ CỬA HÀNG");
        subtitle.setForeground(Color.LIGHT_GRAY);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        menu.add(Box.createVerticalStrut(25));
        menu.add(logo);
        menu.add(Box.createVerticalStrut(8));
        menu.add(subtitle);
        menu.add(Box.createVerticalStrut(25));

        // KHAI BAO CAC NUT
        JButton btnTrangChu = taoNutMenu("Trang chủ");
        JButton btnSanPham = taoNutMenu("Quản lý sản phẩm");
        JButton btnDanhMuc = taoNutMenu("Quản lý danh mục");
        JButton btnKhachHang = taoNutMenu("Quản lý khách hàng");
        JButton btnNhaCungCap = taoNutMenu("Nhà cung cấp");
        JButton btnHoaDon = taoNutMenu("Quản lý hóa đơn");
        JButton btnLichSuHoaDon = taoNutMenu("Lịch sử hóa đơn");
        JButton btnPhieuNhap = taoNutMenu("Phiếu nhập hàng");
        JButton btnLichSuPhieuNhap = taoNutMenu("Lịch sử phiếu nhập");
        JButton btnThongKe = taoNutMenu("Thống kê");
        JButton btnDoiMatKhau = taoNutMenu("Đổi mật khẩu");

        // PHAN QUYEN
        if ("NHANVIEN".equalsIgnoreCase(vaiTro)) {

            btnDanhMuc.setVisible(false);
            btnNhaCungCap.setVisible(false);
            btnPhieuNhap.setVisible(false);
            btnLichSuPhieuNhap.setVisible(false);
            btnThongKe.setVisible(false);
        }

        // THEM CAC NUT VAO MENU
        menu.add(btnTrangChu);
        menu.add(btnSanPham);
        menu.add(btnDanhMuc);
        menu.add(btnKhachHang);
        menu.add(btnNhaCungCap);
        menu.add(btnHoaDon);
        menu.add(btnLichSuHoaDon);
        menu.add(btnPhieuNhap);
        menu.add(btnLichSuPhieuNhap);
        menu.add(btnThongKe);
        menu.add(btnDoiMatKhau);

        menu.add(Box.createVerticalGlue());

        JButton btnThoat = taoNutMenu("Đăng xuất");
        menu.add(btnThoat);
        menu.add(Box.createVerticalStrut(20));

        // NOI DUNG CHINH
        JPanel content = new JPanel(new BorderLayout(20, 20));
        content.setBackground(xanhNhat);
        content.setBorder(
                BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        JLabel tieuDe = new JLabel(
                "HỆ THỐNG QUẢN LÝ CỬA HÀNG"
        );

        tieuDe.setFont(new Font("Arial", Font.BOLD, 27));
        tieuDe.setForeground(xanhDam);

        JLabel moTa = new JLabel(
                "<html>Chào mừng "
                + tenDangNhap
                + " đến với phần mềm quản lý cửa hàng quần áo."
                + "<br>Chọn chức năng ở menu bên trái để bắt đầu làm việc.</html>"
        );

        moTa.setFont(new Font("Arial", Font.PLAIN, 16));

        JPanel welcome = new JPanel();
        welcome.setOpaque(false);
        welcome.setLayout(
                new BoxLayout(welcome, BoxLayout.Y_AXIS)
        );

        welcome.add(tieuDe);
        welcome.add(Box.createVerticalStrut(20));
        welcome.add(moTa);

        JPanel cards = new JPanel(
                new GridLayout(2, 2, 20, 20)
        );

        cards.setOpaque(false);

        cards.add(taoThe(
                "SẢN PHẨM",
                "Quản lý hàng hóa và tồn kho"
        ));

        cards.add(taoThe(
                "KHÁCH HÀNG",
                "Lưu thông tin khách hàng"
        ));

        cards.add(taoThe(
                "HÓA ĐƠN",
                "Quản lý bán hàng"
        ));

        cards.add(taoThe(
                "THỐNG KÊ",
                "Theo dõi hoạt động cửa hàng"
        ));

        content.add(welcome, BorderLayout.NORTH);
        content.add(cards, BorderLayout.CENTER);

        main.add(menu, BorderLayout.WEST);
        main.add(content, BorderLayout.CENTER);

        setContentPane(main);

        // =================================
        // CAC SU KIEN CUA MENU
        // =================================

        btnTrangChu.addActionListener(e -> {
            JOptionPane.showMessageDialog(
                    this,
                    "Bạn đang ở trang chủ!"
            );
        });

        btnSanPham.addActionListener(e -> {
            new SanPhamForm().setVisible(true);
        });

        btnDanhMuc.addActionListener(e -> {
            new DanhMucForm().setVisible(true);
        });

        btnKhachHang.addActionListener(e -> {
            new KhachHangForm().setVisible(true);
        });

        btnNhaCungCap.addActionListener(e -> {
            new NhaCungCapForm().setVisible(true);
        });

        btnHoaDon.addActionListener(e -> {
            new HoaDonForm().setVisible(true);
        });

        btnLichSuHoaDon.addActionListener(e -> {
            new LichSuHoaDonForm().setVisible(true);
        });

        btnPhieuNhap.addActionListener(e -> {
            new PhieuNhapForm().setVisible(true);
        });

        btnLichSuPhieuNhap.addActionListener(e -> {
            new LichSuPhieuNhapForm().setVisible(true);
        });

        btnThongKe.addActionListener(e -> {
            new ThongKeForm().setVisible(true);
        });

        // DOI MAT KHAU
        btnDoiMatKhau.addActionListener(e -> {
            new DoiMatKhauForm(tenDangNhap).setVisible(true);
        });

        // DANG XUAT
        btnThoat.addActionListener(e -> {

            int chon = JOptionPane.showConfirmDialog(
                    this,
                    "Bạn có chắc chắn muốn đăng xuất?",
                    "Xác nhận đăng xuất",
                    JOptionPane.YES_NO_OPTION
            );

            if (chon == JOptionPane.YES_OPTION) {

                new LoginForm().setVisible(true);

                dispose();
            }
        });
    }

    // TAO NUT MENU
    private JButton taoNutMenu(String ten) {

        JButton btn = new JButton(ten);

        btn.setMaximumSize(new Dimension(220, 45));
        btn.setPreferredSize(new Dimension(220, 45));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);

        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(xanhDam);

        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return btn;
    }

    // TAO THE TRANG CHU
    private JPanel taoThe(String ten, String moTa) {

        JPanel card = new JPanel();

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(210, 220, 230)
                        ),
                        BorderFactory.createEmptyBorder(
                                25, 20, 20, 20
                        )
                )
        );

        JLabel lblTen = new JLabel(ten);

        lblTen.setFont(
                new Font("Arial", Font.BOLD, 20)
        );

        lblTen.setForeground(xanhDam);

        JLabel lblMoTa = new JLabel(moTa);

        lblMoTa.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        card.add(lblTen);
        card.add(Box.createVerticalStrut(15));
        card.add(lblMoTa);

        return card;
    }

    // CHUONG TRINH BAT DAU TU MAN HINH DANG NHAP
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });
    }
}
