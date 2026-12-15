package qlsv;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/** Form 5: Quản lý người dùng (thêm, sửa, xóa, tìm kiếm). */
public class UserForm extends JFrame {
    private final String currentUser;   // tài khoản đang đăng nhập (không cho tự xóa)

    private final JTextField txtUser = new JTextField(15);
    private final JPasswordField txtPass = new JPasswordField(15);
    private final JTextField txtName = new JTextField(15);
    private final JTextField txtTim = new JTextField(20);

    private final DefaultTableModel model = Util.model("Tên đăng nhập", "Tên người dùng");
    private final JTable table = new JTable(model);

    public UserForm(String currentUser) {
        this.currentUser = currentUser;
        setTitle("Quản lý người dùng");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Thông tin người dùng"));
        Util.addRow(form, 0, "Tên đăng nhập:", txtUser);
        Util.addRow(form, 1, "Mật khẩu:", txtPass);
        Util.addRow(form, 2, "Tên người dùng:", txtName);
        JLabel note = new JLabel("(Khi sửa, để trống mật khẩu nếu không muốn đổi)");
        note.setFont(note.getFont().deriveFont(Font.ITALIC, 12f));
        Util.addRow(form, 3, "", note);

        JButton btnThem = new JButton("Thêm");
        JButton btnSua = new JButton("Sửa");
        JButton btnXoa = new JButton("Xóa");
        JButton btnMoi = new JButton("Làm mới");
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        btns.add(btnThem);
        btns.add(btnSua);
        btns.add(btnXoa);
        btns.add(btnMoi);

        JPanel north = new JPanel(new BorderLayout());
        north.add(form, BorderLayout.CENTER);
        north.add(btns, BorderLayout.SOUTH);

        JButton btnTim = new JButton("Tìm kiếm");
        JButton btnTatCa = new JButton("Hiện tất cả");
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        search.add(new JLabel("Tìm theo tên đăng nhập / tên:"));
        search.add(txtTim);
        search.add(btnTim);
        search.add(btnTatCa);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        JPanel center = new JPanel(new BorderLayout());
        center.add(search, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);

        add(north, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnMoi.addActionListener(e -> lamMoi());
        btnTim.addActionListener(e -> loadData(txtTim.getText().trim()));
        btnTatCa.addActionListener(e -> {
            txtTim.setText("");
            loadData("");
        });
        txtTim.addActionListener(e -> loadData(txtTim.getText().trim()));
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) hienThiDongChon();
        });

        loadData("");
        setSize(640, 520);
        setLocationRelativeTo(null);
    }

    private void loadData(String keyword) {
        model.setRowCount(0);
        String sql = "SELECT fldUser, fldName FROM tblUser WHERE fldUser LIKE ? OR fldName LIKE ? ORDER BY fldUser";
        try (Connection c = DBConnect.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            String k = "%" + keyword + "%";
            ps.setString(1, k);
            ps.setString(2, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) model.addRow(new Object[]{rs.getString(1), rs.getString(2)});
            }
        } catch (SQLException ex) {
            Util.dbError(this, ex);
        }
    }

    private void hienThiDongChon() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        txtUser.setText(String.valueOf(model.getValueAt(r, 0)));
        txtName.setText(String.valueOf(model.getValueAt(r, 1)));
        txtPass.setText("");
        txtUser.setEditable(false);
    }

    private void them() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());
        String name = txtName.getText().trim();
        if (user.isEmpty() || pass.isEmpty() || name.isEmpty()) {
            Util.warn(this, "Hãy nhập đủ tên đăng nhập, mật khẩu và tên người dùng!");
            return;
        }
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO tblUser(fldUser, fldPassword, fldName) VALUES (?,?,?)")) {
            ps.setString(1, user);
            ps.setString(2, Util.sha256(pass));
            ps.setString(3, name);
            ps.executeUpdate();
            Util.info(this, "Thêm người dùng thành công!");
            lamMoi();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) Util.warn(this, "Tên đăng nhập này đã tồn tại!");
            else Util.dbError(this, ex);
        }
    }

    private void sua() {
        if (table.getSelectedRow() < 0) {
            Util.warn(this, "Hãy chọn một người dùng trong bảng để sửa!");
            return;
        }
        String name = txtName.getText().trim();
        String pass = new String(txtPass.getPassword());
        if (name.isEmpty()) {
            Util.warn(this, "Tên người dùng không được để trống!");
            return;
        }
        String sql = pass.isEmpty()
                ? "UPDATE tblUser SET fldName=? WHERE fldUser=?"
                : "UPDATE tblUser SET fldName=?, fldPassword=? WHERE fldUser=?";
        try (Connection c = DBConnect.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            if (pass.isEmpty()) {
                ps.setString(2, txtUser.getText().trim());
            } else {
                ps.setString(2, Util.sha256(pass));
                ps.setString(3, txtUser.getText().trim());
            }
            ps.executeUpdate();
            Util.info(this, "Cập nhật thành công!");
            lamMoi();
        } catch (SQLException ex) {
            Util.dbError(this, ex);
        }
    }

    private void xoa() {
        if (table.getSelectedRow() < 0) {
            Util.warn(this, "Hãy chọn một người dùng trong bảng để xóa!");
            return;
        }
        String user = txtUser.getText().trim();
        if (user.equals(currentUser)) {
            Util.warn(this, "Bạn không thể xóa tài khoản đang đăng nhập!");
            return;
        }
        if (!Util.confirm(this, "Xóa người dùng " + user + "?")) return;
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM tblUser WHERE fldUser=?")) {
            ps.setString(1, user);
            ps.executeUpdate();
            Util.info(this, "Đã xóa người dùng!");
            lamMoi();
        } catch (SQLException ex) {
            Util.dbError(this, ex);
        }
    }

    private void lamMoi() {
        txtUser.setText("");
        txtPass.setText("");
        txtName.setText("");
        txtTim.setText("");
        txtUser.setEditable(true);
        table.clearSelection();
        loadData("");
    }
}
