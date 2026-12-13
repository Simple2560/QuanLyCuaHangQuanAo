
package view;

import dao.TaiKhoanDAO;
import javax.swing.*;
import java.awt.*;

public class DoiMatKhauForm extends JFrame {

    private final String tenDangNhap;

    private final JPasswordField txtMatKhauCu = new JPasswordField();
    private final JPasswordField txtMatKhauMoi = new JPasswordField();
    private final JPasswordField txtNhapLai = new JPasswordField();

    private final TaiKhoanDAO dao = new TaiKhoanDAO();

    public DoiMatKhauForm(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;

        setTitle("ĐỔI MẬT KHẨU");
        setSize(450, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        taoGiaoDien();
    }

    private void taoGiaoDien() {

        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel(
                "ĐỔI MẬT KHẨU",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(35, 75, 130));

        JPanel form = new JPanel(new GridLayout(3, 2, 12, 15));

        form.add(new JLabel("Mật khẩu hiện tại:"));
        form.add(txtMatKhauCu);

        form.add(new JLabel("Mật khẩu mới:"));
        form.add(txtMatKhauMoi);

        form.add(new JLabel("Nhập lại mật khẩu mới:"));
        form.add(txtNhapLai);

        JButton btnDoi = new JButton("Đổi mật khẩu");
        JButton btnHuy = new JButton("Hủy");

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(btnDoi);
        buttons.add(btnHuy);

        main.add(title, BorderLayout.NORTH);
        main.add(form, BorderLayout.CENTER);
        main.add(buttons, BorderLayout.SOUTH);

        setContentPane(main);

        btnDoi.addActionListener(e -> doiMatKhau());
        btnHuy.addActionListener(e -> dispose());
    }

    private void doiMatKhau() {

        String matKhauCu = new String(txtMatKhauCu.getPassword());
        String matKhauMoi = new String(txtMatKhauMoi.getPassword());
        String nhapLai = new String(txtNhapLai.getPassword());

        if (matKhauCu.isEmpty()
                || matKhauMoi.isEmpty()
                || nhapLai.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "Vui lòng nhập đầy đủ thông tin!"
            );
            return;
        }

        if (matKhauMoi.length() < 8) {
            JOptionPane.showMessageDialog(
                    this, "Mật khẩu mới phải có ít nhất 8 ký tự!"
            );
            return;
        }

        if (!matKhauMoi.equals(nhapLai)) {
            JOptionPane.showMessageDialog(
                    this, "Mật khẩu nhập lại không khớp!"
            );
            return;
        }

        if (matKhauCu.equals(matKhauMoi)) {
            JOptionPane.showMessageDialog(
                    this, "Mật khẩu mới phải khác mật khẩu hiện tại!"
            );
            return;
        }

        try {

            boolean ketQua = dao.doiMatKhau(
                    tenDangNhap,
                    matKhauCu,
                    matKhauMoi
            );

            if (ketQua) {
                JOptionPane.showMessageDialog(
                        this, "Đổi mật khẩu thành công!"
                );

                dispose();

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Mật khẩu hiện tại không chính xác!",
                        "Thông báo",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
