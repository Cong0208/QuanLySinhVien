# Phần mềm quản lý điểm sinh viên (Java Swing + MySQL)

Đồ án Java: quản lý sinh viên, điểm và người dùng, kết nối cơ sở dữ liệu MySQL bằng JDBC.

## Chức năng
- **Đăng nhập** (mật khẩu được mã hóa SHA-256)
- **Quản lý sinh viên**: thêm, sửa, xóa, tìm kiếm (theo mã / tên / lớp)
- **Quản lý điểm sinh viên**: thêm, sửa, xóa, tìm kiếm theo môn học
- **Quản lý người dùng**: thêm, sửa, xóa, tìm kiếm

Chương trình có 5 form: Đăng nhập, Giao diện chính, Quản lý sinh viên, Quản lý điểm, Quản lý người dùng.

## Cấu trúc cơ sở dữ liệu
`tblKhoa`, `tblClass`, `tblSinhVien`, `tblUser`, `tblMon_hoc`, `tblDiem` (xem `sql/QLSinhVien.sql`).

## Yêu cầu
- JDK 11 trở lên
- MySQL 8.x đang chạy (cổng 3306)
- IntelliJ IDEA

## Cách chạy
1. Mở MySQL Workbench (hoặc Navicat/DBeaver), chạy file `sql/QLSinhVien.sql` để tạo CSDL và dữ liệu mẫu.
2. Mở IntelliJ: **File > Open** và chọn thư mục project (có file `pom.xml`). Chờ Maven tải thư viện `mysql-connector-j`.
3. Mở `src/main/java/qlsv/DBConnect.java`, nếu MySQL của bạn đặt mật khẩu cho `root` thì sửa `PASSWORD`.
4. Mở `src/main/java/qlsv/Main.java`, bấm nút chạy (Run) bên cạnh hàm `main`.
5. Đăng nhập bằng tài khoản mẫu: `admin` / `admin123` (hoặc `user` / `123456`).

## Cấu trúc mã nguồn
| File | Vai trò |
|---|---|
| `Main.java` | Điểm khởi động chương trình |
| `DBConnect.java` | Kết nối MySQL |
| `Util.java` | Hàm dùng chung (mã hóa mật khẩu, thông báo, bảng) |
| `LoginForm.java` | Form đăng nhập |
| `MainForm.java` | Giao diện chính |
| `SinhVienForm.java` | Quản lý sinh viên |
| `DiemForm.java` | Quản lý điểm |
| `UserForm.java` | Quản lý người dùng |
