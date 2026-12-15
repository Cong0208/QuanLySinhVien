package qlsv;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/** Form 4: Quản lý điểm sinh viên theo môn học (thêm, sửa, xóa, tìm kiếm). */
public class DiemForm extends JFrame {
    private final JComboBox<Util.Item> cboSV = new JComboBox<>();
    private final JComboBox<Util.Item> cboMon = new JComboBox<>();
    private final JTextField txtDiem = new JTextField(10);
    private final JTextField txtTim = new JTextField(20);

    private final DefaultTableModel model = Util.model("Mã sinh viên", "Họ và tên", "Mã môn", "Tên môn",
            "Số tín chỉ", "Điểm tổng kết");
    private final JTable table = new JTable(model);

    public DiemForm() {
        setTitle("Quản lý điểm sinh viên");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Thông tin điểm"));
        Util.addRow(form, 0, "Sinh viên:", cboSV);
        Util.addRow(form, 1, "Môn học:", cboMon);
        Util.addRow(form, 2, "Điểm tổng kết (0 - 10):", txtDiem);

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
        search.add(new JLabel("Tìm theo mã SV / tên / môn:"));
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

        loadCombo();
        loadData("");

        setSize(800, 560);
        setLocationRelativeTo(null);
    }

    private void loadCombo() {
        cboSV.removeAllItems();
        cboMon.removeAllItems();
        try (Connection c = DBConnect.getConnection(); Statement st = c.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT fldMSV, fldHo_va_ten FROM tblSinhVien ORDER BY fldMSV")) {
                while (rs.next())
                    cboSV.addItem(new Util.Item(rs.getString(1), rs.getString(1) + " - " + rs.getString(2)));
            }
            try (ResultSet rs = st.executeQuery("SELECT fldMa_mon, fldTen_mon FROM tblMon_hoc ORDER BY fldTen_mon")) {
                while (rs.next())
                    cboMon.addItem(new Util.Item(rs.getString(1), rs.getString(1) + " - " + rs.getString(2)));
            }
        } catch (SQLException ex) {
            Util.dbError(this, ex);
        }
    }

    private void loadData(String keyword) {
        model.setRowCount(0);
        String sql = "SELECT d.fldMSV, sv.fldHo_va_ten, d.fldMa_mon, m.fldTen_mon, m.fldSo_tin_chi, d.fldTong_ket "
                + "FROM tblDiem d INNER JOIN tblSinhVien sv ON d.fldMSV = sv.fldMSV "
                + "INNER JOIN tblMon_hoc m ON d.fldMa_mon = m.fldMa_mon "
                + "WHERE d.fldMSV LIKE ? OR sv.fldHo_va_ten LIKE ? OR m.fldTen_mon LIKE ? "
                + "ORDER BY d.fldMSV, d.fldMa_mon";
        try (Connection c = DBConnect.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            String k = "%" + keyword + "%";
            ps.setString(1, k);
            ps.setString(2, k);
            ps.setString(3, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                            rs.getInt(5), rs.getDouble(6)});
                }
            }
        } catch (SQLException ex) {
            Util.dbError(this, ex);
        }
    }

    private void hienThiDongChon() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        Util.select(cboSV, String.valueOf(model.getValueAt(r, 0)));
        Util.select(cboMon, String.valueOf(model.getValueAt(r, 2)));
        txtDiem.setText(String.valueOf(model.getValueAt(r, 5)));
        cboSV.setEnabled(false);    // sinh viên + môn là khóa chính, không đổi khi sửa
        cboMon.setEnabled(false);
    }

    /** Đọc điểm từ ô nhập; trả về null nếu không hợp lệ. */
    private Double docDiem() {
        try {
            double d = Double.parseDouble(txtDiem.getText().trim().replace(',', '.'));
            if (d < 0 || d > 10) throw new NumberFormatException();
            return d;
        } catch (NumberFormatException e) {
            Util.warn(this, "Điểm phải là số từ 0 đến 10!");
            return null;
        }
    }

    private void them() {
        if (cboSV.getSelectedItem() == null || cboMon.getSelectedItem() == null) {
            Util.warn(this, "Chưa có sinh viên hoặc môn học trong CSDL!");
            return;
        }
        if (!cboSV.isEnabled()) {
            Util.warn(this, "Hãy bấm \"Làm mới\" trước khi thêm điểm mới!");
            return;
        }
        Double diem = docDiem();
        if (diem == null) return;
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO tblDiem(fldMa_mon, fldMSV, fldTong_ket) VALUES (?,?,?)")) {
            ps.setString(1, ((Util.Item) cboMon.getSelectedItem()).id);
            ps.setString(2, ((Util.Item) cboSV.getSelectedItem()).id);
            ps.setDouble(3, diem);
            ps.executeUpdate();
            Util.info(this, "Thêm điểm thành công!");
            lamMoi();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) Util.warn(this, "Sinh viên này đã có điểm môn này rồi! Hãy chọn dòng đó để sửa.");
            else Util.dbError(this, ex);
        }
    }

    private void sua() {
        if (table.getSelectedRow() < 0) {
            Util.warn(this, "Hãy chọn một dòng điểm trong bảng để sửa!");
            return;
        }
        Double diem = docDiem();
        if (diem == null) return;
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE tblDiem SET fldTong_ket=? WHERE fldMa_mon=? AND fldMSV=?")) {
            ps.setDouble(1, diem);
            ps.setString(2, ((Util.Item) cboMon.getSelectedItem()).id);
            ps.setString(3, ((Util.Item) cboSV.getSelectedItem()).id);
            ps.executeUpdate();
            Util.info(this, "Cập nhật điểm thành công!");
            lamMoi();
        } catch (SQLException ex) {
            Util.dbError(this, ex);
        }
    }

    private void xoa() {
        if (table.getSelectedRow() < 0) {
            Util.warn(this, "Hãy chọn một dòng điểm trong bảng để xóa!");
            return;
        }
        if (!Util.confirm(this, "Xóa điểm đã chọn?")) return;
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM tblDiem WHERE fldMa_mon=? AND fldMSV=?")) {
            ps.setString(1, ((Util.Item) cboMon.getSelectedItem()).id);
            ps.setString(2, ((Util.Item) cboSV.getSelectedItem()).id);
            ps.executeUpdate();
            Util.info(this, "Đã xóa điểm!");
            lamMoi();
        } catch (SQLException ex) {
            Util.dbError(this, ex);
        }
    }

    private void lamMoi() {
        txtDiem.setText("");
        txtTim.setText("");
        cboSV.setEnabled(true);
        cboMon.setEnabled(true);
        table.clearSelection();
        loadData("");
    }
}
