package qlsv;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Form 1: Đăng nhập hệ thống. */
public class LoginForm extends JFrame {
    private final JTextField txtUser = new JTextField(18);
    private final JPasswordField txtPass = new JPasswordField(18);

    public LoginForm() {
        setTitle("Đăng nhập hệ thống");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel title = new JLabel("QUẢN LÝ ĐIỂM SINH VIÊN", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        title.setBorder(BorderFactory.createEmptyBorder(14, 10, 6, 10));

        JPanel form = new JPanel(new GridBagLayout());
        Util.addRow(form, 0, "Tên đăng nhập:", txtUser);
        Util.addRow(form, 1, "Mật khẩu:", txtPass);

        JButton btnLogin = new JButton("Đăng nhập");
        JButton btnExit = new JButton("Thoát");
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        btns.add(btnLogin);
        btns.add(btnExit);

        add(title, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(btns, BorderLayout.SOUTH);

        btnLogin.addActionListener(e -> login());
        btnExit.addActionListener(e -> System.exit(0));
        getRootPane().setDefaultButton(btnLogin);   // nhấn Enter = Đăng nhập

        pack();
        setSize(Math.max(getWidth(), 420), getHeight());
        setLocationRelativeTo(null);
    }

    private void login() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            Util.warn(this, "Vui lòng nhập tên đăng nhập và mật khẩu!");
            return;
        }
        String sql = "SELECT fldName FROM tblUser WHERE fldUser = ? AND fldPassword = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, user);
            ps.setString(2, Util.sha256(pass));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    new MainForm(user, rs.getString(1)).setVisible(true);
                    dispose();
                } else {
                    Util.warn(this, "Sai tên đăng nhập hoặc mật khẩu!");
                    txtPass.setText("");
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Không kết nối được MySQL.\nKiểm tra MySQL đã chạy chưa, đã import file sql/QLSinhVien.sql chưa, "
                            + "và mật khẩu trong DBConnect.java.\n\nChi tiết: " + ex.getMessage(),
                    "Lỗi kết nối", JOptionPane.ERROR_MESSAGE);
        }
    }
}
