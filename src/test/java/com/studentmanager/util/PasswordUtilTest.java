package com.studentmanager.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordUtilTest {

    @Test
    void chapNhanDungMatKhauVaTuChoiSai() {
        String stored = PasswordUtil.hash("mật khẩu 1".toCharArray());
        assertTrue(PasswordUtil.verify("mật khẩu 1".toCharArray(), stored));
        assertFalse(PasswordUtil.verify("mật khẩu 2".toCharArray(), stored));
    }

    @Test
    void cungMatKhauChoChuoiBamKhacNhau() {
        assertNotEquals(PasswordUtil.hash("abc".toCharArray()), PasswordUtil.hash("abc".toCharArray()));
    }

    @Test
    void chuoiLuuSaiDangThiTuChoi() {
        assertFalse(PasswordUtil.verify("abc".toCharArray(), "abc"));
    }
}
