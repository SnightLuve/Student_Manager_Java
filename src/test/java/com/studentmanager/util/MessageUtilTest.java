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
        assertTrue(MessageUtil.translate(new SQLException("x", "23000", 2627)).contains("bị trùng"));
        assertTrue(MessageUtil.translate(new SQLException("x", "08S01", 0)).contains("Không kết nối được"));
    }
}
