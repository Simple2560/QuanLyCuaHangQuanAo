
package view;

import dao.TaiKhoanDAO;
import javax.swing.*;
import java.awt.*;

public class LoginForm extends JFrame {

    private final JTextField txtTaiKhoan = new JTextField();
    private final JPasswordField txtMatKhau = new JPasswordField();

    private final TaiKhoanDAO dao = new TaiKhoanDAO();

    public LoginForm() {
        setTitle("ĐĂNG NHẬP - FASHION STORE");
        setSize(450, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        taoGiaoDien();
    }

    private void taoGiaoDien() {

        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        main.setBackground(new Color(240, 244, 249));

        JLabel title = new JLabel(
                "FASHION STORE",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(new Color(32, 55, 90));

        JLabel subtitle = new JLabel(
                "ĐĂNG NHẬP HỆ THỐNG",
                SwingConstants.CENTER
        );

        subtitle.setFont(new Font("Arial", Font.BOLD, 15));

        JPanel header = new JPanel(new GridLayout(2, 1, 5, 5));
        header.setOpaque(false);
        header.add(title);
        header.add(subtitle);

        JPanel form = new JPanel(new GridLayout(2, 2, 12, 18));
        form.setOpaque(false);

        form.add(new JLabel("Tên đăng nhập:"));
        form.add(txtTaiKhoan);

        form.add(new JLabel("Mật khẩu:"));
        form.add(txtMatKhau);

        JButton btnDangNhap = new JButton("ĐĂNG NHẬP");
        JButton btnThoat = new JButton("THOÁT");

        btnDangNhap.setBackground(new Color(32, 55, 90));
        btnDangNhap.setForeground(Color.WHITE);
        btnDangNhap.setFont(new Font("Arial", Font.BOLD, 14));

        JPanel buttons = new JPanel(new GridLayout(1, 2, 12, 10));
        buttons.setOpaque(false);
        buttons.add(btnDangNhap);
        buttons.add(btnThoat);

        JPanel center = new JPanel(new BorderLayout(15, 20));
        center.setOpaque(false);
        center.add(form, BorderLayout.CENTER);
        center.add(buttons, BorderLayout.SOUTH);

        main.add(header, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);

        setContentPane(main);

        btnDangNhap.addActionListener(e -> dangNhap());

        btnThoat.addActionListener(e -> System.exit(0));

        txtMatKhau.addActionListener(e -> dangNhap());
    }

    private void dangNhap() {

        String taiKhoan = txtTaiKhoan.getText().trim();
        String matKhau = new String(txtMatKhau.getPassword());

        if (taiKhoan.isEmpty() || matKhau.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng nhập đầy đủ tài khoản và mật khẩu!"
            );
            return;
        }

        try {

            TaiKhoanDAO.ThongTinDangNhap thongTin =
                    dao.dangNhap(taiKhoan, matKhau);

            if (thongTin == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Tài khoản hoặc mật khẩu không chính xác!",
                        "Đăng nhập thất bại",
                        JOptionPane.ERROR_MESSAGE
                );

                txtMatKhau.setText("");
                txtMatKhau.requestFocus();

                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Đăng nhập thành công!\n"
                    + "Xin chào: " + thongTin.getHoTen()
                    + "\nVai trò: " + thongTin.getVaiTro()
            );

            new MainForm(
        thongTin.getVaiTro(),
        taiKhoan
).setVisible(true);
        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Không thể đăng nhập:\n" + e.getMessage(),
                    "Lỗi hệ thống",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });
    }
}
