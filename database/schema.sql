-- =====================================================================
--  CSDL: student_manager  (Microsoft SQL Server 2017 trở lên)
--  Chạy toàn bộ file này một lần (SSMS: F5, hoặc sqlcmd -i) để tạo CSDL,
--  bảng và dữ liệu mẫu. Chạy lại file sẽ XÓA và tạo lại toàn bộ dữ liệu.
--  Lưu ý: chuỗi tiếng Việt phải có tiền tố N'...' và cột kiểu NVARCHAR.
-- =====================================================================
-- Bắt buộc cho filtered index (sqlcmd mặc định tắt QUOTED_IDENTIFIER, SSMS thì bật)
SET QUOTED_IDENTIFIER ON;
SET ANSI_NULLS ON;
GO

USE master;
GO

IF DB_ID(N'student_manager') IS NOT NULL
BEGIN
    ALTER DATABASE student_manager SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE student_manager;
END
GO

CREATE DATABASE student_manager COLLATE Vietnamese_CI_AS;
GO

USE student_manager;
GO

-- ---------------------------------------------------------------------
-- 1. Tài khoản đăng nhập (mật khẩu lưu dạng băm SHA-256, hex chữ thường)
-- ---------------------------------------------------------------------
CREATE TABLE users (
    user_id       INT IDENTITY(1,1) PRIMARY KEY,
    username      VARCHAR(50)   NOT NULL UNIQUE,
    password_hash CHAR(64)      NOT NULL,
    full_name     NVARCHAR(100) NOT NULL,
    role          VARCHAR(10)   NOT NULL DEFAULT 'USER'
                  CONSTRAINT ck_users_role CHECK (role IN ('ADMIN', 'USER')),
    created_at    DATETIME2     NOT NULL DEFAULT SYSDATETIME()
);

-- ---------------------------------------------------------------------
-- 2. Khoa
-- ---------------------------------------------------------------------
CREATE TABLE faculties (
    faculty_id   VARCHAR(10)   PRIMARY KEY,
    faculty_name NVARCHAR(100) NOT NULL UNIQUE
);

-- ---------------------------------------------------------------------
-- 3. Lớp (thuộc 1 khoa)
-- ---------------------------------------------------------------------
CREATE TABLE classes (
    class_id    VARCHAR(15)   PRIMARY KEY,
    class_name  NVARCHAR(100) NOT NULL,
    course_year SMALLINT      NOT NULL CONSTRAINT ck_classes_year CHECK (course_year >= 2000),
    faculty_id  VARCHAR(10)   NOT NULL,
    CONSTRAINT fk_classes_faculty FOREIGN KEY (faculty_id)
        REFERENCES faculties (faculty_id) ON UPDATE CASCADE ON DELETE NO ACTION
);

-- ---------------------------------------------------------------------
-- 4. Sinh viên (thuộc 1 lớp)
-- ---------------------------------------------------------------------
CREATE TABLE students (
    student_id    VARCHAR(15)   PRIMARY KEY,
    full_name     NVARCHAR(100) NOT NULL,
    gender        NVARCHAR(5)   NOT NULL
                  CONSTRAINT ck_students_gender CHECK (gender IN (N'Nam', N'Nữ', N'Khác')),
    date_of_birth DATE          NOT NULL,
    email         VARCHAR(100)  NULL,
    phone         VARCHAR(15)   NULL,
    address       NVARCHAR(255) NULL,
    class_id      VARCHAR(15)   NOT NULL,
    CONSTRAINT fk_students_class FOREIGN KEY (class_id)
        REFERENCES classes (class_id) ON UPDATE CASCADE ON DELETE NO ACTION
);

-- Email là duy nhất nhưng cho phép nhiều sinh viên chưa có email (NULL).
-- (UNIQUE thường của SQL Server chỉ cho phép một giá trị NULL.)
CREATE UNIQUE INDEX ux_students_email ON students (email) WHERE email IS NOT NULL;
CREATE INDEX idx_students_name ON students (full_name);

-- ---------------------------------------------------------------------
-- 5. Môn học
-- ---------------------------------------------------------------------
CREATE TABLE subjects (
    subject_id   VARCHAR(10)   PRIMARY KEY,
    subject_name NVARCHAR(100) NOT NULL,
    credits      TINYINT       NOT NULL CONSTRAINT ck_subjects_credits CHECK (credits > 0 AND credits <= 10)
);

-- ---------------------------------------------------------------------
-- 6. Điểm (quan hệ n-n giữa sinh viên và môn học)
-- ---------------------------------------------------------------------
CREATE TABLE scores (
    student_id VARCHAR(15)  NOT NULL,
    subject_id VARCHAR(10)  NOT NULL,
    semester   VARCHAR(10)  NOT NULL,          -- ví dụ: 2025-1
    score      DECIMAL(4,2) NOT NULL CONSTRAINT ck_scores_score CHECK (score >= 0 AND score <= 10),
    CONSTRAINT pk_scores PRIMARY KEY (student_id, subject_id, semester),
    CONSTRAINT fk_scores_student FOREIGN KEY (student_id)
        REFERENCES students (student_id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_scores_subject FOREIGN KEY (subject_id)
        REFERENCES subjects (subject_id) ON UPDATE CASCADE ON DELETE NO ACTION
);
GO

-- =====================================================================
--  DỮ LIỆU MẪU
-- =====================================================================
-- HASHBYTES trả về chữ hoa nên dùng LOWER để khớp với PasswordUtil (Java)
INSERT INTO users (username, password_hash, full_name, role) VALUES
('admin', LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256', 'admin123'), 2)), N'Quản trị viên', 'ADMIN'),
('user',  LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256', 'user123'), 2)),  N'Giáo vụ khoa',  'USER');

INSERT INTO faculties VALUES
('CNTT', N'Công nghệ thông tin'),
('KT',   N'Kinh tế'),
('NN',   N'Ngoại ngữ');

INSERT INTO classes VALUES
('CNTT01', N'Công nghệ thông tin 1', 2023, 'CNTT'),
('CNTT02', N'Công nghệ thông tin 2', 2023, 'CNTT'),
('KT01',   N'Kế toán 1',             2024, 'KT'),
('NN01',   N'Ngôn ngữ Anh 1',        2024, 'NN');

INSERT INTO students VALUES
('SV001', N'Nguyễn Văn An',   N'Nam', '2005-03-12', 'an.nv@example.com',    '0912345678', N'Hà Nội',    'CNTT01'),
('SV002', N'Trần Thị Bình',   N'Nữ',  '2005-07-25', 'binh.tt@example.com',  '0987654321', N'Hải Phòng', 'CNTT01'),
('SV003', N'Lê Hoàng Cường',  N'Nam', '2005-11-02', 'cuong.lh@example.com', '0905123456', N'Đà Nẵng',   'CNTT02'),
('SV004', N'Phạm Minh Dũng',  N'Nam', '2006-01-19', 'dung.pm@example.com',  '0938111222', N'Nam Định',  'KT01'),
('SV005', N'Hoàng Thu Hà',    N'Nữ',  '2006-05-30', 'ha.ht@example.com',    '0977333444', N'Thái Bình', 'KT01'),
('SV006', N'Vũ Ngọc Lan',     N'Nữ',  '2006-09-14', 'lan.vn@example.com',   '0966555666', N'Ninh Bình', 'NN01'),
('SV007', N'Đỗ Quang Huy',    N'Nam', '2005-12-08', 'huy.dq@example.com',   '0911777888', N'Bắc Ninh',  'CNTT02'),
('SV008', N'Bùi Phương Linh', N'Nữ',  '2006-02-21', 'linh.bp@example.com',  '0944999000', N'Hưng Yên',  'NN01');

INSERT INTO subjects VALUES
('JAVA', N'Công nghệ Java',         3),
('CSDL', N'Cơ sở dữ liệu',          3),
('CTDL', N'Cấu trúc dữ liệu và GT', 4),
('ENG1', N'Tiếng Anh 1',            2),
('KTVM', N'Kinh tế vi mô',          3);

INSERT INTO scores VALUES
('SV001', 'JAVA', '2025-1', 8.5),
('SV001', 'CSDL', '2025-1', 7.0),
('SV002', 'JAVA', '2025-1', 9.0),
('SV002', 'CTDL', '2025-1', 6.5),
('SV003', 'JAVA', '2025-1', 5.5),
('SV004', 'KTVM', '2025-1', 7.5),
('SV005', 'KTVM', '2025-1', 8.0),
('SV006', 'ENG1', '2025-1', 9.5),
('SV007', 'CSDL', '2025-1', 4.0),
('SV008', 'ENG1', '2025-1', 8.0);
GO
