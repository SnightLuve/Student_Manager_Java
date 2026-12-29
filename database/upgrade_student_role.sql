/* =====================================================================
   NÂNG CẤP: thêm quyền Sinh viên (STUDENT) cho CSDL đã tạo từ trước.
   GIỮ NGUYÊN dữ liệu đang có, chạy lại nhiều lần cũng không sao.
   CSDL tạo mới bằng schema.sql đã có sẵn phần này, không cần chạy.

   Cách chạy: mở file trong SSMS rồi nhấn F5, hoặc
       sqlcmd -S localhost -U sa -P <mat_khau> -C -f 65001 -b -i database/upgrade_student_role.sql
   ===================================================================== */
USE student_manager;
GO
SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;   -- bắt buộc với chỉ mục có lọc
GO
IF COL_LENGTH('users', 'student_id') IS NULL
    ALTER TABLE users ADD student_id VARCHAR(15) NULL
        CONSTRAINT FK_users_students REFERENCES students (student_id) ON DELETE SET NULL;
GO
ALTER TABLE users DROP CONSTRAINT IF EXISTS CK_users_role;
ALTER TABLE users ADD CONSTRAINT CK_users_role CHECK (role IN ('ADMIN', 'USER', 'STUDENT'));
ALTER TABLE users DROP CONSTRAINT IF EXISTS CK_users_student;
ALTER TABLE users ADD CONSTRAINT CK_users_student CHECK (student_id IS NULL OR role = 'STUDENT');
GO
IF NOT EXISTS (SELECT * FROM sys.indexes WHERE name = 'UX_users_student' AND object_id = OBJECT_ID('users'))
    CREATE UNIQUE INDEX UX_users_student ON users (student_id) WHERE student_id IS NOT NULL;
GO
PRINT N'Đã thêm quyền Sinh viên. Dữ liệu cũ được giữ nguyên.';
GO
