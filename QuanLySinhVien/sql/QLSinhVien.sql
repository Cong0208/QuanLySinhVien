-- =====================================================
--  CSDL: QLSinhVien  (MySQL 8.x)
--  Chạy file này trong MySQL Workbench / Navicat / DBeaver
-- =====================================================
DROP DATABASE IF EXISTS QLSinhVien;
CREATE DATABASE QLSinhVien CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE QLSinhVien;

-- Bảng khoa
CREATE TABLE tblKhoa (
    fldMa_khoa  NVARCHAR(50)  NOT NULL PRIMARY KEY,
    fldTen_khoa NVARCHAR(50)  NOT NULL,
    fldSDT      NVARCHAR(15),
    fldEmail    NVARCHAR(250)
);

-- Bảng lớp
CREATE TABLE tblClass (
    fldMa_lop     NVARCHAR(50) NOT NULL PRIMARY KEY,
    fldTen_lop    NVARCHAR(50) NOT NULL,
    fldHe_dao_tao NVARCHAR(50),
    fldMa_khoa    NVARCHAR(50) NOT NULL,
    FOREIGN KEY (fldMa_khoa) REFERENCES tblKhoa(fldMa_khoa)
);

-- Bảng sinh viên
CREATE TABLE tblSinhVien (
    fldMSV       NVARCHAR(50)  NOT NULL PRIMARY KEY,
    fldHo_va_ten NVARCHAR(50)  NOT NULL,
    fldNgay_sinh VARCHAR(20),
    fldGioi_tinh BIT           NOT NULL DEFAULT 1,   -- 1 = Nam, 0 = Nữ
    fldDia_chi   NVARCHAR(250),
    fldMa_lop    NVARCHAR(50)  NOT NULL,
    FOREIGN KEY (fldMa_lop) REFERENCES tblClass(fldMa_lop)
);

-- Bảng người dùng (mật khẩu lưu dạng SHA-256)
CREATE TABLE tblUser (
    fldUser     NVARCHAR(50) NOT NULL PRIMARY KEY,
    fldPassword NVARCHAR(64) NOT NULL,
    fldName     NVARCHAR(50) NOT NULL
);

-- Bảng môn học
CREATE TABLE tblMon_hoc (
    fldMa_mon     NVARCHAR(50) NOT NULL PRIMARY KEY,
    fldTen_mon    NVARCHAR(50) NOT NULL,
    fldSo_tin_chi TINYINT      NOT NULL
);

-- Bảng điểm
CREATE TABLE tblDiem (
    fldMa_mon    NVARCHAR(50) NOT NULL,
    fldMSV       NVARCHAR(50) NOT NULL,
    fldTong_ket  FLOAT        NOT NULL,
    PRIMARY KEY (fldMa_mon, fldMSV),
    FOREIGN KEY (fldMa_mon) REFERENCES tblMon_hoc(fldMa_mon) ON DELETE CASCADE,
    FOREIGN KEY (fldMSV)    REFERENCES tblSinhVien(fldMSV)   ON DELETE CASCADE
);

-- ================= DỮ LIỆU MẪU =================
INSERT INTO tblKhoa VALUES
 ('CNTT', 'Công nghệ thông tin', '0243111222', 'cntt@school.edu.vn'),
 ('KT',   'Kinh tế',            '0243333444', 'kt@school.edu.vn');

INSERT INTO tblClass VALUES
 ('TH30.13', 'Tin học 30.13', 'Đại học', 'CNTT'),
 ('TH30.14', 'Tin học 30.14', 'Đại học', 'CNTT'),
 ('KT30.01', 'Kế toán 30.01', 'Đại học', 'KT');

INSERT INTO tblSinhVien VALUES
 ('2823152511', 'Lê Thành Công',   '15/03/2004', 1, 'Hà Nội',    'TH30.13'),
 ('2823152512', 'Nguyễn Thị Lan',  '20/07/2004', 0, 'Hải Phòng', 'TH30.13'),
 ('2823152513', 'Trần Văn Minh',   '05/11/2003', 1, 'Nam Định',  'TH30.14'),
 ('2823152514', 'Phạm Thu Hà',     '12/01/2004', 0, 'Hà Nam',    'KT30.01');

-- Tài khoản mẫu:  admin / admin123   và   user / 123456
INSERT INTO tblUser VALUES
 ('admin', SHA2('admin123', 256), 'Quản trị viên'),
 ('user',  SHA2('123456', 256),   'Nhân viên');

INSERT INTO tblMon_hoc VALUES
 ('LTJ',  'Lập trình Java',        3),
 ('CSDL', 'Cơ sở dữ liệu',         3),
 ('MMT',  'Mạng máy tính',         2);

INSERT INTO tblDiem VALUES
 ('LTJ',  '2823152511', 8.5),
 ('CSDL', '2823152511', 9.0),
 ('LTJ',  '2823152512', 7.0),
 ('MMT',  '2823152513', 6.5);
