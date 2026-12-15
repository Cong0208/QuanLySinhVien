package qlsv;

import javax.swing.*;

/** Chạy class này để khởi động chương trình. */
public class Main {
    public static void main(String[] args) {
        Util.setupLookAndFeel();
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
