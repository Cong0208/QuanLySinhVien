package qlsv;

import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.SQLException;
import java.util.Collections;

/** Các hàm dùng chung cho các form. */
public class Util {

    /** Mục trong ComboBox: id dùng cho CSDL, label hiển thị cho người dùng. */
    public static class Item {
        public final String id;
        public final String label;

        public Item(String id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    /** Mã hóa mật khẩu SHA-256 (giống hàm SHA2(..., 256) của MySQL). */
    public static String sha256(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] b = md.digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte x : b) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Bảng không cho sửa trực tiếp trên ô. */
    public static DefaultTableModel model(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    public static void info(Component p, String msg) {
        JOptionPane.showMessageDialog(p, msg, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void warn(Component p, String msg) {
        JOptionPane.showMessageDialog(p, msg, "Cảnh báo", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirm(Component p, String msg) {
        return JOptionPane.showConfirmDialog(p, msg, "Xác nhận", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Hiển thị lỗi CSDL bằng tiếng Việt dễ hiểu. */
    public static void dbError(Component p, SQLException ex) {
        String msg;
        switch (ex.getErrorCode()) {
            case 1062: msg = "Dữ liệu bị trùng khóa (đã tồn tại)."; break;
            case 1451: msg = "Không thể xóa vì dữ liệu đang được sử dụng ở nơi khác."; break;
            case 1452: msg = "Dữ liệu tham chiếu không tồn tại (lớp / sinh viên / môn học)."; break;
            default: msg = "Lỗi cơ sở dữ liệu: " + ex.getMessage();
        }
        JOptionPane.showMessageDialog(p, msg, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    /** Thêm một dòng "nhãn + ô nhập" vào panel dùng GridBagLayout. */
    public static void addRow(JPanel p, int row, String label, JComponent comp) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        p.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        p.add(comp, c);
    }

    /** Chọn mục trong ComboBox theo id. */
    public static void select(JComboBox<Item> cbo, String id) {
        for (int i = 0; i < cbo.getItemCount(); i++) {
            if (cbo.getItemAt(i).id.equals(id)) {
                cbo.setSelectedIndex(i);
                return;
            }
        }
    }

    /** Đặt font hỗ trợ tiếng Việt cho toàn bộ giao diện. */
    public static void setupLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        for (Object key : Collections.list(UIManager.getDefaults().keys())) {
            if (UIManager.get(key) instanceof FontUIResource) {
                UIManager.put(key, new FontUIResource("Segoe UI", Font.PLAIN, 14));
            }
        }
    }
}
