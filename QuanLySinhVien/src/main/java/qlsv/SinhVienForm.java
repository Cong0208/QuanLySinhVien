package qlsv;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Form 3: Quản lý sinh viên (thêm, sửa, xóa, tìm kiếm). */
public class SinhVienForm extends JFrame {
    private final JTextField txtMa = new JTextField(15);
    private final JTextField txtTen = new JTextField(15);
    private final JTextField txtNgaySinh = new JTextField(15);
    private final JRadioButton radNam = new JRadioButton("Nam", true);
    private final JRadioButton radNu = new JRadioButton("Nữ");
    private final JComboBox<Util.Item> cboLop = new JComboBox<>();
    private final JTextField txtDiaChi = new JTextField(15);
    private final JTextField txtTim = new JTextField(20);

    private final DefaultTableModel model = Util.model("Mã sinh viên", "Họ và tên", "Lớp", "Khoa",
            "Ngày sinh", "Giới tính", "Địa chỉ");
    private final JTable table = new JTable(model);

    public SinhVienForm() {
        setTitle("Quản lý sinh viên");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // ----- Khu nhập liệu -----
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Thông tin sinh viên"));
        ButtonGroup bg = new ButtonGroup();
        bg.add(radNam);
        bg.add(radNu);
        JPanel gender = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        gender.add(radNam);
        gender.add(radNu);
        Util.addRow(form, 0, "Mã sinh viên:", txtMa);
        Util.addRow(form, 1, "Họ và tên:", txtTen);
        Util.addRow(form, 2, "Ngày sinh (dd/MM/yyyy):", txtNgaySinh);
        Util.addRow(form, 3, "Giới tính:", gender);
        Util.addRow(form, 4, "Lớp:", cboLop);
        Util.addRow(form, 5, "Địa chỉ:", txtDiaChi);

        // ----- Nút chức năng -----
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

        // ----- Tìm kiếm -----
        JButton btnTim = new JButton("Tìm kiếm");
        JButton btnTatCa = new JButton("Hiện tất cả");
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        search.add(new JLabel("Tìm theo mã / tên / lớp:"));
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

        // ----- Sự kiện -----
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

        loadLop();
        loadData("");

        setSize(820, 600);
        setLocationRelativeTo(null);
    }

    // ================= Tải dữ liệu =================
    private void loadLop() {
        cboLop.removeAllItems();
        try (Connection c = DBConnect.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT fldMa_lop, fldTen_lop FROM tblClass ORDER BY fldTen_lop")) {
            while (rs.next()) cboLop.addItem(new Util.Item(rs.getString(1), rs.getString(2)));
        } catch (SQLException ex) {
            Util.dbError(this, ex);
        }
    }

    private void loadData(String keyword) {
        model.setRowCount(0);
        String sql = "SELECT sv.fldMSV, sv.fldHo_va_ten, lp.fldTen_lop, k.fldTen_khoa, sv.fldNgay_sinh, "
                + "sv.fldGioi_tinh, sv.fldDia_chi "
                + "FROM tblSinhVien sv INNER JOIN tblClass lp ON sv.fldMa_lop = lp.fldMa_lop "
                + "INNER JOIN tblKhoa k ON lp.fldMa_khoa = k.fldMa_khoa "
                + "WHERE sv.fldMSV LIKE ? OR sv.fldHo_va_ten LIKE ? OR lp.fldTen_lop LIKE ? "
                + "ORDER BY sv.fldMSV";
        try (Connection c = DBConnect.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            String k = "%" + keyword + "%";
            ps.setString(1, k);
            ps.setString(2, k);
            ps.setString(3, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                            rs.getString(5), rs.getBoolean(6) ? "Nam" : "Nữ", rs.getString(7)});
                }
            }
        } catch (SQLException ex) {
            Util.dbError(this, ex);
        }
    }

    private void hienThiDongChon() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        txtMa.setText(String.valueOf(model.getValueAt(r, 0)));
        txtTen.setText(String.valueOf(model.getValueAt(r, 1)));
        String lop = String.valueOf(model.getValueAt(r, 2));
        for (int i = 0; i < cboLop.getItemCount(); i++) {
            if (cboLop.getItemAt(i).label.equals(lop)) {
                cboLop.setSelectedIndex(i);
                break;
            }
        }
        Object ns = model.getValueAt(r, 4);
        txtNgaySinh.setText(ns == null ? "" : ns.toString());
        if ("Nam".equals(model.getValueAt(r, 5))) radNam.setSelected(true);
        else radNu.setSelected(true);
        Object dc = model.getValueAt(r, 6);
        txtDiaChi.setText(dc == null ? "" : dc.toString());
        txtMa.setEditable(false);   // không cho sửa mã khi đang chỉnh sửa
    }

    // ================= Chức năng =================
    private boolean hopLe() {
        if (txtMa.getText().trim().isEmpty() || txtTen.getText().trim().isEmpty()) {
            Util.warn(this, "Mã sinh viên và Họ tên không được để trống!");
            return false;
        }
        if (cboLop.getSelectedItem() == null) {
            Util.warn(this, "Chưa có lớp nào. Hãy thêm dữ liệu lớp vào CSDL trước!");
            return false;
        }
        String ns = txtNgaySinh.getText().trim();
        if (!ns.isEmpty()) {
            try {
                LocalDate.parse(ns, DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT));
            } catch (DateTimeParseException e) {
                Util.warn(this, "Ngày sinh không hợp lệ! Nhập theo dạng dd/MM/yyyy, ví dụ 15/03/2004.");
                return false;
            }
        }
        return true;
    }

    private void them() {
        if (!hopLe()) return;
        String sql = "INSERT INTO tblSinhVien(fldMSV, fldHo_va_ten, fldNgay_sinh, fldGioi_tinh, fldDia_chi, fldMa_lop) "
                + "VALUES (?,?,?,?,?,?)";
        try (Connection c = DBConnect.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txtMa.getText().trim());
            ps.setString(2, txtTen.getText().trim());
            ps.setString(3, txtNgaySinh.getText().trim());
            ps.setBoolean(4, radNam.isSelected());
            ps.setString(5, txtDiaChi.getText().trim());
            ps.setString(6, ((Util.Item) cboLop.getSelectedItem()).id);
            ps.executeUpdate();
            Util.info(this, "Thêm sinh viên thành công!");
            lamMoi();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) Util.warn(this, "Mã sinh viên này đã tồn tại!");
            else Util.dbError(this, ex);
        }
    }

    private void sua() {
        if (table.getSelectedRow() < 0) {
            Util.warn(this, "Hãy chọn một sinh viên trong bảng để sửa!");
            return;
        }
        if (!hopLe()) return;
        String sql = "UPDATE tblSinhVien SET fldHo_va_ten=?, fldNgay_sinh=?, fldGioi_tinh=?, fldDia_chi=?, fldMa_lop=? "
                + "WHERE fldMSV=?";
        try (Connection c = DBConnect.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txtTen.getText().trim());
            ps.setString(2, txtNgaySinh.getText().trim());
            ps.setBoolean(3, radNam.isSelected());
            ps.setString(4, txtDiaChi.getText().trim());
            ps.setString(5, ((Util.Item) cboLop.getSelectedItem()).id);
            ps.setString(6, txtMa.getText().trim());
            ps.executeUpdate();
            Util.info(this, "Cập nhật thành công!");
            lamMoi();
        } catch (SQLException ex) {
            Util.dbError(this, ex);
        }
    }

    private void xoa() {
        if (table.getSelectedRow() < 0) {
            Util.warn(this, "Hãy chọn một sinh viên trong bảng để xóa!");
            return;
        }
        String ma = txtMa.getText().trim();
        if (!Util.confirm(this, "Xóa sinh viên " + ma + "?\n(Điểm của sinh viên này cũng sẽ bị xóa)")) return;
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM tblSinhVien WHERE fldMSV=?")) {
            ps.setString(1, ma);
            ps.executeUpdate();
            Util.info(this, "Đã xóa sinh viên!");
            lamMoi();
        } catch (SQLException ex) {
            Util.dbError(this, ex);
        }
    }

    private void lamMoi() {
        txtMa.setText("");
        txtTen.setText("");
        txtNgaySinh.setText("");
        txtDiaChi.setText("");
        radNam.setSelected(true);
        if (cboLop.getItemCount() > 0) cboLop.setSelectedIndex(0);
        txtMa.setEditable(true);
        txtTim.setText("");
        table.clearSelection();
        loadData("");
    }
}
