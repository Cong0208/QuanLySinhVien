package qlsv;

import javax.swing.*;
import java.awt.*;

/** Form 2: Giao diện chương trình (menu chính). */
public class MainForm extends JFrame {
    private final String userLogin;

    public MainForm(String userLogin, String userName) {
        this.userLogin = userLogin;
        setTitle("Phần mềm quản lý điểm sinh viên");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel hello = new JLabel("Xin chào, " + userName + "!", SwingConstants.CENTER);
        hello.setFont(hello.getFont().deriveFont(Font.BOLD, 18f));
        hello.setBorder(BorderFactory.createEmptyBorder(16, 10, 10, 10));

        JButton btnSV = new JButton("Quản lý sinh viên");
        JButton btnDiem = new JButton("Quản lý điểm sinh viên");
        JButton btnUser = new JButton("Quản lý người dùng");
        JButton btnLogout = new JButton("Đăng xuất");
        JButton btnExit = new JButton("Thoát");

        JPanel menu = new JPanel(new GridLayout(0, 1, 0, 10));
        menu.setBorder(BorderFactory.createEmptyBorder(10, 60, 20, 60));
        menu.add(btnSV);
        menu.add(btnDiem);
        menu.add(btnUser);
        menu.add(btnLogout);
        menu.add(btnExit);

        add(hello, BorderLayout.NORTH);
        add(menu, BorderLayout.CENTER);

        btnSV.addActionListener(e -> new SinhVienForm().setVisible(true));
        btnDiem.addActionListener(e -> new DiemForm().setVisible(true));
        btnUser.addActionListener(e -> new UserForm(this.userLogin).setVisible(true));
        btnLogout.addActionListener(e -> {
            new LoginForm().setVisible(true);
            dispose();
        });
        btnExit.addActionListener(e -> System.exit(0));

        pack();
        setSize(Math.max(getWidth(), 420), getHeight());
        setLocationRelativeTo(null);
    }
}
