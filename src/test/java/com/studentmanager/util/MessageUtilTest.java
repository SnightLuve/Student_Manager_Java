package com.studentmanager.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import org.junit.jupiter.api.Test;

class MessageUtilTest {

    @Test
    void phanBietLoiNguoiDungVaLoiHeThong() {
        assertTrue(MessageUtil.isUserError(new SQLException("trùng khóa", "23000", 2627)));
        assertTrue(MessageUtil.isUserError(new SQLException("khóa ngoại", "23000", 547)));
        assertFalse(MessageUtil.isUserError(new SQLException("mất kết nối", "08S01", 0)));
    }

    @Test
    void dichLoiSangTiengViet() {
        assertTrue(MessageUtil.translate(new SQLException("x", "23000", 2627)).contains("đã tồn tại"));
        assertTrue(MessageUtil.translate(new SQLException("index 'UX_students_email'", "23000", 2601)).startsWith("Email"));
        assertTrue(MessageUtil.translate(new SQLException("constraint 'PK_students'", "23000", 2627)).startsWith("Mã"));
        assertTrue(MessageUtil.translate(new SQLException("constraint 'UQ_faculties_name'", "23000", 2627)).startsWith("Tên"));
        assertTrue(MessageUtil.translate(new SQLException("x", "08S01", 0)).contains("Không kết nối được"));
    }
}
