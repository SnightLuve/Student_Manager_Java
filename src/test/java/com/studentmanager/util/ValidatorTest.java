package com.studentmanager.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import javax.swing.JComboBox;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import org.junit.jupiter.api.Test;

class ValidatorTest {

    private final Validator v = new Validator();

    private static JTextField field(String text) {
        return new JTextField(text);
    }

    @Test
    void duLieuDungThiKhongBaoLoi() {
        assertEquals("CNTT", v.code(field(" cntt "), "Mã", 10));
        assertEquals("an@example.com", v.email(field("an@example.com"), "Email", true));
        assertEquals("0912345678", v.phone(field("0912345678"), "SĐT", true));
        assertEquals(LocalDate.of(2006, 3, 15), v.date(field("15/03/2006"), "Ngày sinh", true));
        assertEquals(new BigDecimal("8.5"), v.score(field("8,5"), "Điểm"));
        assertNull(v.score(field(""), "Điểm"));
        assertDoesNotThrow(v::throwIfInvalid);
    }

    @Test
    void gomMoiLoiVaoMotLanBao() {
        v.text(field("  "), "Họ tên", true, 100);
        v.code(field("mã có dấu"), "Mã", 20);
        v.date(field("31/02/2006"), "Ngày sinh", true);
        v.email(field("an.nguyen@"), "Email", false);
        v.phone(field("09123"), "SĐT", false);
        v.integer(field("0"), "Tín chỉ", 1, 10);
        v.score(field("10,5"), "Điểm");
        v.score(field("-1"), "Điểm");
        ValidationException e = assertThrows(ValidationException.class, v::throwIfInvalid);
        assertEquals(8, e.getErrors().size());
    }

    @Test
    void comboBoxChuaChonThiBaoLoi() {
        JComboBox<String> combo = new JComboBox<>(new String[] {"CNTT", "KT"});
        assertEquals("CNTT", v.choice(combo, "khoa"));
        combo.setSelectedIndex(-1);
        assertNull(v.choice(combo, "khoa"));
        assertThrows(ValidationException.class, v::throwIfInvalid);
    }

    @Test
    void quaDoDaiThiBaoLoi() {
        v.text(field("a".repeat(11)), "Mã", true, 10);
        assertThrows(ValidationException.class, v::throwIfInvalid);
    }

    @Test
    void hoTenChiGomChuCai() {
        assertEquals("Trần Thị O'Neil", v.personName(field("  Trần  Thị O'Neil "), "Họ tên", 100));
        assertEquals("Y-Blốp Êban", v.personName(field("Y-Blốp Êban"), "Họ tên", 100));
        assertDoesNotThrow(v::throwIfInvalid);
        for (String wrong : new String[] {"", "12345 @#", "An 2", "<b>An</b>", "-"}) {
            assertNull(v.personName(field(wrong), "Họ tên", 100));
        }
        assertEquals(5, v.getErrors().size());
    }

    @Test
    void khoangTrangThuaVaSoCoDau() {
        assertEquals("Môn A", v.text(field(" Môn \u00A0 A "), "Tên", true, 100));
        assertEquals(5, v.integer(field("5"), "Tín chỉ", 1, 10));
        assertDoesNotThrow(v::throwIfInvalid);
        assertNull(v.integer(field("+5"), "Tín chỉ", 1, 10));
        assertNull(v.newPassword(new JPasswordField("      "), "Mật khẩu"));
        assertEquals(2, v.getErrors().size());
    }

    @Test
    void tenDangNhapVaMatKhau() {
        assertEquals("an.nguyen", v.username(field(" an.nguyen "), "Tên đăng nhập"));
        assertArrayEquals(" mk 123".toCharArray(), v.newPassword(new JPasswordField(" mk 123"), "Mật khẩu"));
        assertDoesNotThrow(v::throwIfInvalid);

        for (String wrong : new String[] {"", "an", "nguyễn", "có cách", "a".repeat(51)}) {
            assertNull(v.username(field(wrong), "Tên đăng nhập"));
        }
        assertNull(v.newPassword(new JPasswordField("12345"), "Mật khẩu"));
        assertNull(v.newPassword(new JPasswordField("a".repeat(65)), "Mật khẩu"));
        assertEquals(7, v.getErrors().size());
    }
}
