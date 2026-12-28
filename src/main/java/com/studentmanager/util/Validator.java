package com.studentmanager.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.text.JTextComponent;

/**
 * Kiểm tra dữ liệu trên biểu mẫu. Mỗi hàm đọc một ô, đánh dấu đỏ nếu sai và gom lỗi lại.
 * Gọi {@link #throwIfInvalid()} sau khi đã đọc hết các ô.
 *
 * <p>Ô không bắt buộc mà để trống thì hàm trả về null.
 */
public final class Validator {

    /** STRICT để từ chối ngày không tồn tại như 31/02. */
    public static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final Pattern CODE = Pattern.compile("[A-Za-z0-9_-]+");
    private static final Pattern EMAIL = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}");
    private static final Pattern PHONE = Pattern.compile("0\\d{9}");

    private final List<String> errors = new ArrayList<>();

    /** Mã (khóa chính): bắt buộc, chỉ gồm chữ không dấu, số, gạch ngang, gạch dưới. */
    public String code(JTextComponent field, String label, int maxLength) {
        String value = text(field, label, true, maxLength);
        if (value != null && !CODE.matcher(value).matches()) {
            return fail(field, label + " chỉ gồm chữ không dấu, số, dấu - và _");
        }
        return value == null ? null : value.toUpperCase();
    }

    public String text(JTextComponent field, String label, boolean required, int maxLength) {
        String value = field.getText().trim();
        field.putClientProperty("JComponent.outline", null);
        if (value.isEmpty()) {
            return required ? fail(field, label + " không được để trống") : null;
        }
        if (value.length() > maxLength) {
            return fail(field, label + " dài tối đa " + maxLength + " ký tự");
        }
        return value;
    }

    public String email(JTextComponent field, String label, boolean required) {
        String value = text(field, label, required, 100);
        if (value != null && !EMAIL.matcher(value).matches()) {
            return fail(field, label + " không đúng định dạng");
        }
        return value;
    }

    public String phone(JTextComponent field, String label, boolean required) {
        String value = text(field, label, required, 15);
        if (value != null && !PHONE.matcher(value).matches()) {
            return fail(field, label + " phải có 10 chữ số, bắt đầu bằng 0");
        }
        return value;
    }

    public LocalDate date(JTextComponent field, String label, boolean required) {
        String value = text(field, label, required, 10);
        if (value == null) {
            return null;
        }
        try {
            return LocalDate.parse(value, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            return fail(field, label + " không hợp lệ, nhập theo dạng dd/MM/yyyy");
        }
    }

    /** Số nguyên bắt buộc trong khoảng [min, max]. */
    public Integer integer(JTextComponent field, String label, int min, int max) {
        String value = text(field, label, true, 10);
        if (value == null) {
            return null;
        }
        try {
            int number = Integer.parseInt(value);
            if (number >= min && number <= max) {
                return number;
            }
        } catch (NumberFormatException e) {
            // Báo cùng một lỗi với trường hợp ngoài khoảng ở bên dưới
        }
        return fail(field, label + " phải là số nguyên từ " + min + " đến " + max);
    }

    /** Điểm 0–10, tối đa 2 chữ số thập phân, chấp nhận dấu phẩy. Để trống nếu chưa có điểm. */
    public BigDecimal score(JTextComponent field, String label) {
        String value = text(field, label, false, 10);
        if (value == null) {
            return null;
        }
        if (value.matches("\\d{1,2}([.,]\\d{1,2})?")) {
            BigDecimal number = new BigDecimal(value.replace(',', '.'));
            if (number.compareTo(BigDecimal.TEN) <= 0) {
                return number;
            }
        }
        return fail(field, label + " phải là số từ 0 đến 10, tối đa 2 chữ số thập phân");
    }

    /** Mục đang chọn trong JComboBox, bắt buộc phải chọn. */
    public <E> E choice(JComboBox<E> comboBox, String label) {
        comboBox.putClientProperty("JComponent.outline", null);
        int index = comboBox.getSelectedIndex();
        return index < 0 ? fail(comboBox, "Hãy chọn " + label) : comboBox.getItemAt(index);
    }

    /** Lỗi riêng của từng màn hình, ví dụ ngày kết thúc phải sau ngày bắt đầu. */
    public void require(boolean condition, JComponent field, String message) {
        if (!condition) {
            fail(field, message);
        }
    }

    public void throwIfInvalid() throws ValidationException {
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    private <R> R fail(JComponent field, String message) {
        field.putClientProperty("JComponent.outline", "error");
        errors.add(message);
        return null;
    }
}
