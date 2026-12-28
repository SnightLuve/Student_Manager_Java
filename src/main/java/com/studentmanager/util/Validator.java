package com.studentmanager.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.regex.Pattern;
import javax.swing.JComponent;

/**
 * Các hàm kiểm tra dữ liệu nhập. Mỗi hàm ném {@link ValidationException}
 * với thông báo tiếng Việt rõ ràng nếu dữ liệu không hợp lệ.
 */
public final class Validator {

    /** Định dạng ngày dùng thống nhất trên giao diện. */
    public static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^0\\d{9}$");
    private static final Pattern CODE = Pattern.compile("^[A-Za-z0-9_]+$");

    private Validator() {
    }

    /** Bắt buộc nhập + giới hạn độ dài. Trả về chuỗi đã trim. */
    public static String required(String value, String label, int maxLength, JComponent field)
            throws ValidationException {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty()) {
            throw new ValidationException(label + " không được để trống.", field);
        }
        return maxLength(v, label, maxLength, field);
    }

    /** Không bắt buộc nhập nhưng giới hạn độ dài. Trả về null nếu rỗng. */
    public static String optional(String value, String label, int maxLength, JComponent field)
            throws ValidationException {
        String v = value == null ? "" : value.trim();
        return v.isEmpty() ? null : maxLength(v, label, maxLength, field);
    }

    private static String maxLength(String v, String label, int max, JComponent field)
            throws ValidationException {
        if (v.length() > max) {
            throw new ValidationException(label + " không được dài quá " + max + " ký tự.", field);
        }
        return v;
    }

    /** Mã (khóa chính): bắt buộc, chỉ gồm chữ không dấu, số, gạch dưới. */
    public static String code(String value, String label, int maxLength, JComponent field)
            throws ValidationException {
        String v = required(value, label, maxLength, field).toUpperCase();
        if (!CODE.matcher(v).matches()) {
            throw new ValidationException(label + " chỉ gồm chữ không dấu, số và dấu gạch dưới.", field);
        }
        return v;
    }

    public static String email(String value, JComponent field) throws ValidationException {
        String v = optional(value, "Email", 100, field);
        if (v != null && !EMAIL.matcher(v).matches()) {
            throw new ValidationException("Email không đúng định dạng (ví dụ: ten@example.com).", field);
        }
        return v;
    }

    public static String phone(String value, JComponent field) throws ValidationException {
        String v = optional(value, "Số điện thoại", 15, field);
        if (v != null && !PHONE.matcher(v).matches()) {
            throw new ValidationException("Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0.", field);
        }
        return v;
    }

    /** Ngày dạng dd/MM/yyyy, không được ở tương lai. */
    public static LocalDate pastDate(String value, String label, JComponent field) throws ValidationException {
        String v = required(value, label, 10, field);
        try {
            LocalDate date = LocalDate.parse(v, DATE_FORMAT);
            if (date.isAfter(LocalDate.now())) {
                throw new ValidationException(label + " không được lớn hơn ngày hiện tại.", field);
            }
            return date;
        } catch (DateTimeParseException e) {
            throw new ValidationException(label + " không hợp lệ. Định dạng đúng: dd/MM/yyyy.", field);
        }
    }

    /** Số nguyên trong khoảng [min, max]. */
    public static int intInRange(String value, String label, int min, int max, JComponent field)
            throws ValidationException {
        String v = required(value, label, 11, field);
        try {
            int n = Integer.parseInt(v);
            if (n < min || n > max) {
                throw new ValidationException(label + " phải từ " + min + " đến " + max + ".", field);
            }
            return n;
        } catch (NumberFormatException e) {
            throw new ValidationException(label + " phải là số nguyên.", field);
        }
    }

    /** Số thực trong khoảng [min, max] (dùng cho điểm). */
    public static BigDecimal decimalInRange(String value, String label, double min, double max, JComponent field)
            throws ValidationException {
        String v = required(value, label, 10, field).replace(',', '.');
        try {
            BigDecimal d = new BigDecimal(v);
            if (d.doubleValue() < min || d.doubleValue() > max) {
                throw new ValidationException(label + " phải từ " + min + " đến " + max + ".", field);
            }
            return d;
        } catch (NumberFormatException e) {
            throw new ValidationException(label + " phải là số.", field);
        }
    }

    public static String formatDate(LocalDate date) {
        return date == null ? "" : date.format(DATE_FORMAT);
    }
}
