/* =====================================================================
   HỆ THỐNG QUẢN LÝ SINH VIÊN - SQL Server 2017 trở lên
   Tạo CSDL student_manager: 8 bảng, 2 view và dữ liệu mẫu.

   Cách chạy: mở file trong SSMS rồi nhấn F5, hoặc
       sqlcmd -S localhost -U sa -P <mat_khau> -C -f 65001 -i database/schema.sql

   CẢNH BÁO: chạy lại file này sẽ XÓA và tạo lại toàn bộ dữ liệu.
   ===================================================================== */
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
SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;   -- bắt buộc với chỉ mục có lọc
GO

/* ---------------------------------------------------------------------
   1. CÁC BẢNG (tạo bảng cha trước, bảng con sau)
   --------------------------------------------------------------------- */

-- Khoa
CREATE TABLE faculties (
    faculty_id   VARCHAR(10)   NOT NULL,
    faculty_name NVARCHAR(100) NOT NULL,
    phone        VARCHAR(15)   NULL,
    CONSTRAINT PK_faculties PRIMARY KEY (faculty_id),
    CONSTRAINT UQ_faculties_name UNIQUE (faculty_name)
);

-- Lớp
CREATE TABLE classes (
    class_id    VARCHAR(15)   NOT NULL,
    class_name  NVARCHAR(100) NOT NULL,
    course_year SMALLINT      NOT NULL,         -- năm nhập học
    faculty_id  VARCHAR(10)   NOT NULL,
    CONSTRAINT PK_classes PRIMARY KEY (class_id),
    CONSTRAINT FK_classes_faculties FOREIGN KEY (faculty_id) REFERENCES faculties (faculty_id),
    CONSTRAINT CK_classes_year CHECK (course_year >= 2000)
);

-- Sinh viên
CREATE TABLE students (
    student_id    VARCHAR(15)    NOT NULL,
    full_name     NVARCHAR(100)  NOT NULL,
    gender        NVARCHAR(5)    NOT NULL,
    date_of_birth DATE           NOT NULL,
    email         VARCHAR(100)   NULL,
    phone         VARCHAR(15)    NULL,
    address       NVARCHAR(200)  NULL,
    status        VARCHAR(12)    NOT NULL CONSTRAINT DF_students_status DEFAULT 'STUDYING',
    photo         VARBINARY(MAX) NULL,
    class_id      VARCHAR(15)    NOT NULL,
    CONSTRAINT PK_students PRIMARY KEY (student_id),
    CONSTRAINT FK_students_classes FOREIGN KEY (class_id) REFERENCES classes (class_id),
    CONSTRAINT CK_students_gender CHECK (gender IN (N'Nam', N'Nữ', N'Khác')),
    CONSTRAINT CK_students_status CHECK (status IN ('STUDYING', 'PAUSED', 'GRADUATED', 'DROPPED'))
);
-- Email không trùng, nhưng nhiều sinh viên có thể cùng để trống
CREATE UNIQUE INDEX UX_students_email ON students (email) WHERE email IS NOT NULL;
CREATE INDEX IX_students_class ON students (class_id);
CREATE INDEX IX_classes_faculty ON classes (faculty_id);

-- Tài khoản đăng nhập
CREATE TABLE users (
    user_id       INT IDENTITY(1,1) NOT NULL,
    username      VARCHAR(50)       NOT NULL,
    password_hash VARCHAR(255)      NOT NULL,   -- PBKDF2 có muối, xem PasswordUtil.java
    full_name     NVARCHAR(100)     NOT NULL,
    role          VARCHAR(10)       NOT NULL CONSTRAINT DF_users_role DEFAULT 'USER',
    is_active     BIT               NOT NULL CONSTRAINT DF_users_active DEFAULT 1,
    student_id    VARCHAR(15)       NULL,       -- chỉ có ở tài khoản sinh viên
    CONSTRAINT PK_users PRIMARY KEY (user_id),
    CONSTRAINT UQ_users_username UNIQUE (username),
    CONSTRAINT CK_users_role CHECK (role IN ('ADMIN', 'USER', 'STUDENT')),
    CONSTRAINT CK_users_student CHECK (student_id IS NULL OR role = 'STUDENT'),
    -- Xóa sinh viên thì tài khoản vẫn còn để giữ nhật ký, nhưng không đăng nhập được nữa
    CONSTRAINT FK_users_students FOREIGN KEY (student_id) REFERENCES students (student_id) ON DELETE SET NULL
);
-- Mỗi sinh viên có nhiều nhất một tài khoản
CREATE UNIQUE INDEX UX_users_student ON users (student_id) WHERE student_id IS NOT NULL;

-- Môn học. Hệ số cuối kỳ = 100 - chuyên cần - giữa kỳ nên không lưu
CREATE TABLE subjects (
    subject_id        VARCHAR(10)   NOT NULL,
    subject_name      NVARCHAR(100) NOT NULL,
    credits           TINYINT       NOT NULL,
    attendance_weight TINYINT       NOT NULL CONSTRAINT DF_subjects_attendance DEFAULT 10,
    midterm_weight    TINYINT       NOT NULL CONSTRAINT DF_subjects_midterm DEFAULT 30,
    CONSTRAINT PK_subjects PRIMARY KEY (subject_id),
    CONSTRAINT UQ_subjects_name UNIQUE (subject_name),
    CONSTRAINT CK_subjects_credits CHECK (credits BETWEEN 1 AND 10),
    CONSTRAINT CK_subjects_weights CHECK (attendance_weight + midterm_weight < 100)
);

-- Học kỳ
CREATE TABLE semesters (
    semester_id   VARCHAR(10)  NOT NULL,
    semester_name NVARCHAR(50) NOT NULL,
    start_date    DATE         NOT NULL,
    end_date      DATE         NOT NULL,
    CONSTRAINT PK_semesters PRIMARY KEY (semester_id),
    CONSTRAINT UQ_semesters_name UNIQUE (semester_name),
    CONSTRAINT CK_semesters_dates CHECK (end_date > start_date)
);

-- Điểm: mỗi sinh viên có một dòng cho mỗi môn trong mỗi học kỳ
CREATE TABLE scores (
    student_id       VARCHAR(15)  NOT NULL,
    subject_id       VARCHAR(10)  NOT NULL,
    semester_id      VARCHAR(10)  NOT NULL,
    attendance_score DECIMAL(4,2) NULL,
    midterm_score    DECIMAL(4,2) NULL,
    final_score      DECIMAL(4,2) NULL,
    CONSTRAINT PK_scores PRIMARY KEY (student_id, subject_id, semester_id),
    CONSTRAINT FK_scores_students FOREIGN KEY (student_id) REFERENCES students (student_id) ON DELETE CASCADE,
    CONSTRAINT FK_scores_subjects FOREIGN KEY (subject_id) REFERENCES subjects (subject_id),
    CONSTRAINT FK_scores_semesters FOREIGN KEY (semester_id) REFERENCES semesters (semester_id),
    CONSTRAINT CK_scores_attendance CHECK (attendance_score BETWEEN 0 AND 10),
    CONSTRAINT CK_scores_midterm CHECK (midterm_score BETWEEN 0 AND 10),
    CONSTRAINT CK_scores_final CHECK (final_score BETWEEN 0 AND 10)
);
CREATE INDEX IX_scores_subject ON scores (subject_id);
CREATE INDEX IX_scores_semester ON scores (semester_id);

-- Nhật ký thao tác
CREATE TABLE activity_logs (
    log_id     BIGINT IDENTITY(1,1) NOT NULL,
    user_id    INT                  NOT NULL,
    action     VARCHAR(20)          NOT NULL,
    table_name VARCHAR(30)          NULL,
    record_id  VARCHAR(60)          NULL,
    created_at DATETIME2(0)         NOT NULL CONSTRAINT DF_logs_created DEFAULT SYSDATETIME(),
    CONSTRAINT PK_activity_logs PRIMARY KEY (log_id),
    CONSTRAINT FK_logs_users FOREIGN KEY (user_id) REFERENCES users (user_id)
);
CREATE INDEX IX_logs_user ON activity_logs (user_id);
GO

/* ---------------------------------------------------------------------
   2. VIEW TÍNH ĐIỂM (không lưu giá trị tính được vào bảng)
   --------------------------------------------------------------------- */

-- Điểm tổng kết, điểm chữ và điểm thang 4 của từng dòng điểm.
-- Thiếu một điểm thành phần thì total_score, letter_grade, grade_point là NULL.
CREATE VIEW vw_score_details AS
SELECT sc.student_id, st.full_name, st.class_id, c.faculty_id,
       sc.subject_id, sb.subject_name, sb.credits,
       sc.semester_id, se.semester_name,
       sc.attendance_score, sc.midterm_score, sc.final_score,
       t.total_score,
       CASE WHEN t.total_score >= 8.5 THEN 'A'
            WHEN t.total_score >= 7.0 THEN 'B'
            WHEN t.total_score >= 5.5 THEN 'C'
            WHEN t.total_score >= 4.0 THEN 'D'
            WHEN t.total_score IS NOT NULL THEN 'F' END AS letter_grade,
       CASE WHEN t.total_score >= 8.5 THEN 4
            WHEN t.total_score >= 7.0 THEN 3
            WHEN t.total_score >= 5.5 THEN 2
            WHEN t.total_score >= 4.0 THEN 1
            WHEN t.total_score IS NOT NULL THEN 0 END AS grade_point
FROM scores sc
JOIN students  st ON st.student_id  = sc.student_id
JOIN classes   c  ON c.class_id     = st.class_id
JOIN subjects  sb ON sb.subject_id  = sc.subject_id
JOIN semesters se ON se.semester_id = sc.semester_id
CROSS APPLY (SELECT CAST(ROUND((sc.attendance_score * sb.attendance_weight
                              + sc.midterm_score    * sb.midterm_weight
                              + sc.final_score      * (100 - sb.attendance_weight - sb.midterm_weight)) / 100.0, 1)
                         AS DECIMAL(4,1)) AS total_score) t;
GO

-- Điểm trung bình học kỳ thang 4, tính theo trọng số tín chỉ
CREATE VIEW vw_semester_gpa AS
SELECT student_id, full_name, class_id, faculty_id, semester_id, semester_name,
       SUM(credits) AS total_credits,
       SUM(CASE WHEN grade_point = 0 THEN credits ELSE 0 END) AS failed_credits,
       CAST(SUM(1.0 * grade_point * credits) / SUM(credits) AS DECIMAL(4,2)) AS gpa
FROM vw_score_details
WHERE grade_point IS NOT NULL
GROUP BY student_id, full_name, class_id, faculty_id, semester_id, semester_name;
GO

/* ---------------------------------------------------------------------
   3. DỮ LIỆU MẪU
   --------------------------------------------------------------------- */
SET NOCOUNT ON;

-- admin / admin123  và  user / user123
INSERT INTO users (username, password_hash, full_name, role) VALUES
('admin', 'pbkdf2$600000$n+Z8WbgO7yCocL+/HNNXXw==$Nv/Fxs6Rxx/LI05EEVlREHDmI/qyVN5+hLF9rdbtVok=', N'Quản trị viên', 'ADMIN'),
('user',  'pbkdf2$600000$9MUjRxVNb7xM49DZWkaICw==$k+fA3RvUX1LlIx5wpmzNeMoucI151VhYxg0pDCeEy5g=', N'Giáo vụ khoa',  'USER');

INSERT INTO faculties (faculty_id, faculty_name, phone) VALUES
('CNTT', N'Công nghệ thông tin', '0241234567'),
('KT',   N'Kinh tế',             '0241234568'),
('NN',   N'Ngoại ngữ',           NULL);

INSERT INTO classes (class_id, class_name, course_year, faculty_id) VALUES
('CNTT01', N'Công nghệ thông tin 1',  2024, 'CNTT'),
('CNTT02', N'Công nghệ thông tin 2',  2024, 'CNTT'),
('KTPM01', N'Kỹ thuật phần mềm 1',    2024, 'CNTT'),
('QTKD01', N'Quản trị kinh doanh 1',  2024, 'KT'),
('NNA01',  N'Ngôn ngữ Anh 1',         2025, 'NN');

INSERT INTO students (student_id, full_name, gender, date_of_birth, email, phone, address, status, class_id) VALUES
('SV001', N'Nguyễn Văn An',    N'Nam', '2006-03-15', 'an.nguyen@example.com',  '0912345678', N'Hà Nội',     'STUDYING', 'CNTT01'),
('SV002', N'Trần Thị Bình',    N'Nữ',  '2006-09-02', 'binh.tran@example.com',  '0923456781', N'Hải Phòng',  'STUDYING', 'CNTT01'),
('SV003', N'Lê Hoàng Cường',   N'Nam', '2005-12-21', 'cuong.le@example.com',   '0934567812', N'Nam Định',   'STUDYING', 'CNTT02'),
('SV004', N'Phạm Thu Dung',    N'Nữ',  '2006-06-08', 'dung.pham@example.com',  '0945678123', N'Hà Nội',     'STUDYING', 'KTPM01'),
('SV005', N'Hoàng Minh Đức',   N'Nam', '2005-01-30', 'duc.hoang@example.com',  '0956781234', N'Thái Bình',  'PAUSED',   'KTPM01'),
('SV006', N'Vũ Ngọc Hà',       N'Nữ',  '2006-11-17', 'ha.vu@example.com',      '0967812345', N'Hà Nội',     'STUDYING', 'QTKD01'),
('SV007', N'Đặng Quốc Khánh',  N'Nam', '2005-09-02', NULL,                     '0978123456', N'Nghệ An',    'STUDYING', 'QTKD01'),
('SV008', N'Bùi Lan Hương',    N'Nữ',  '2006-04-25', 'huong.bui@example.com',  NULL,         N'Hà Nam',     'STUDYING', 'CNTT02'),
('SV009', N'Đỗ Văn Nam',       N'Nam', '2006-07-12', 'nam.do@example.com',     '0989123456', N'Bắc Ninh',   'STUDYING', 'CNTT02'),
('SV010', N'Ngô Thị Mai',      N'Nữ',  '2006-02-28', NULL,                     NULL,         NULL,          'STUDYING', 'NNA01');

-- sv001 / sinhvien123
INSERT INTO users (username, password_hash, full_name, role, student_id) VALUES
('sv001', 'pbkdf2$600000$TCcJe/JYGRB7eGYj0Luo9Q==$IjLj9HQO1emirY6kU9tj7Mf0PLjS8iQSFqXuatbjm4s=', N'Nguyễn Văn An', 'STUDENT', 'SV001');

INSERT INTO subjects (subject_id, subject_name, credits, attendance_weight, midterm_weight) VALUES
('CSDL', N'Cơ sở dữ liệu',                  3, 10, 30),
('CTDL', N'Cấu trúc dữ liệu và giải thuật', 4, 10, 30),
('JAVA', N'Công nghệ Java',                 3, 10, 30),
('MMT',  N'Mạng máy tính',                  3, 10, 20),
('TRR',  N'Toán rời rạc',                   2, 10, 30);

INSERT INTO semesters (semester_id, semester_name, start_date, end_date) VALUES
('2025-2', N'Học kỳ 2, 2025–2026', '2026-01-12', '2026-06-20'),
('2026-1', N'Học kỳ 1, 2026–2027', '2026-08-17', '2026-12-31');

INSERT INTO scores (student_id, subject_id, semester_id, attendance_score, midterm_score, final_score) VALUES
('SV001', 'CTDL', '2025-2', 9.0,  7.5, 8.0),
('SV001', 'JAVA', '2026-1', 9.0,  8.0, 8.5),
('SV001', 'CSDL', '2026-1', 8.0,  7.0, 7.5),
('SV002', 'CTDL', '2025-2', 10.0, 9.0, 8.5),
('SV002', 'JAVA', '2026-1', 10.0, 9.0, 9.0),
('SV002', 'CSDL', '2026-1', 9.0,  8.5, 8.0),
('SV003', 'TRR',  '2025-2', 5.0,  3.0, 3.5),   -- trượt, học lại ở học kỳ sau
('SV003', 'TRR',  '2026-1', 8.0,  6.0, 6.5),
('SV003', 'JAVA', '2026-1', 6.0,  5.0, 5.5),
('SV004', 'CSDL', '2026-1', 9.0,  7.0, 6.5),
('SV004', 'MMT',  '2026-1', 8.0,  7.0, 7.5),
('SV006', 'TRR',  '2026-1', 7.0,  5.0, 4.0),
('SV007', 'TRR',  '2026-1', 9.0,  8.0, NULL),  -- chưa thi cuối kỳ
('SV008', 'JAVA', '2026-1', 8.0,  6.5, 7.0),
('SV009', 'JAVA', '2026-1', 4.0,  3.0, 2.5),   -- bị cảnh báo học tập
('SV009', 'CSDL', '2026-1', 5.0,  4.0, 4.0);
GO
PRINT N'Đã tạo xong CSDL student_manager.';
GO
