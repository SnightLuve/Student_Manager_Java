package com.studentmanager.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPasswordField;
import javax.swing.text.JTextComponent;

/**
 * Kiểm tra dữ liệu người dùng nhập và gom lỗi lại để báo một lần.
 * Với ô trên biểu mẫu, hàm đọc ô đó và đánh dấu đỏ nếu sai.
 * Gọi {@link #throwIfInvalid()} sau khi đã đọc hết các ô.
 *
 * <p>Ô không bắt buộc mà để trống thì hàm trả về null.
 */
public final class Validator {

    /** STRICT để từ chối ngày không tồn tại như 31/02. */
    public static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final int MIN_AGE = 17;
    private static final int MAX_AGE = 100;
    private static final int MIN_USERNAME = 3;
    private static final int MAX_USERNAME = 50;
    private static final int MIN_PASSWORD = 6;
    private static final int MAX_PASSWORD = 64;
    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9._-]+");
    private static final Pattern CODE = Pattern.compile("[A-Za-z0-9_-]+");
    private static final Pattern EMAIL = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}");
    private static final Pattern PHONE = Pattern.compile("0\\d{9}");
    private static final Pattern PERSON_NAME = Pattern.compile("\\p{L}[\\p{L}\\p{M} .'’-]*");
    private static final Pattern SPACES = Pattern.compile("[\\s\\u00A0]+");

    private final List<String> errors = new ArrayList<>();

    // ----- Kiểm tra một chuỗi, dùng cho dữ liệu đọc từ file -----

    /** Mã (khóa chính): bắt buộc, chỉ gồm chữ không dấu, số, gạch ngang, gạch dưới. */
    public String code(String input, String label, int maxLength) {
        String value = text(input, label, true, maxLength);
        if (value != null && !CODE.matcher(value).matches()) {
            return fail(label + " chỉ gồm chữ không dấu, số, dấu - và _");
        }
        return value == null ? null : value.toUpperCase();
    }

    /** Bỏ khoảng trắng thừa ở hai đầu và ở giữa, để "Môn  A" và "Môn A" không thành hai tên khác nhau. */
    public String text(String input, String label, boolean required, int maxLength) {
        String value = SPACES.matcher(input).replaceAll(" ").trim();
        if (value.isEmpty()) {
            return required ? fail(label + " không được để trống") : null;
        }
        if (value.length() > maxLength) {
            return fail(label + " dài tối đa " + maxLength + " ký tự");
        }
        return value;
    }

    /** Họ tên người: bắt buộc, chỉ gồm chữ cái (có dấu hoặc không), khoảng trắng và các dấu . ' - */
    public String personName(String input, String label, int maxLength) {
        String value = text(input, label, true, maxLength);
        if (value != null && !PERSON_NAME.matcher(value).matches()) {
            return fail(label + " chỉ gồm chữ cái, khoảng trắng và các dấu . ' -");
        }
        return value;
    }

    public String email(String input, String label, boolean required) {
        String value = text(input, label, required, 100);
        if (value != null && !EMAIL.matcher(value).matches()) {
            return fail(label + " không đúng định dạng");
        }
        return value;
    }

    public String phone(String input, String label, boolean required) {
        String value = text(input, label, required, 15);
        if (value != null && !PHONE.matcher(value).matches()) {
            return fail(label + " phải có 10 chữ số, bắt đầu bằng 0");
        }
        return value;
    }

    public LocalDate date(String input, String label, boolean required) {
        String value = text(input, label, required, 10);
        if (value == null) {
            return null;
        }
        try {
            return LocalDate.parse(value, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            return fail(label + " không hợp lệ, nhập theo dạng dd/MM/yyyy");
        }
    }

    /** Ngày sinh của sinh viên, bắt buộc và phải hợp lý với tuổi đi học. */
    public LocalDate birthDate(String input, String label) {
        LocalDate birth = date(input, label, true);
        LocalDate today = LocalDate.now();
        if (birth != null && (birth.isAfter(today.minusYears(MIN_AGE)) || birth.isBefore(today.minusYears(MAX_AGE)))) {
            return fail(label + " không hợp lý, sinh viên phải từ " + MIN_AGE + " đến " + MAX_AGE + " tuổi");
        }
        return birth;
    }

    /** Tên đăng nhập: bắt buộc, 3–50 ký tự, không dấu, không có khoảng trắng. */
    public String username(String input, String label) {
        String value = text(input, label, true, MAX_USERNAME);
        if (value == null) {
            return null;
        }
        if (value.length() < MIN_USERNAME) {
            return fail(label + " phải có ít nhất " + MIN_USERNAME + " ký tự");
        }
        return USERNAME.matcher(value).matches() ? value
                : fail(label + " chỉ gồm chữ không dấu, số, dấu chấm, - và _");
    }

    // ----- Kiểm tra ô nhập trên biểu mẫu -----

    public String username(JTextComponent field, String label) {
        return check(field, () -> username(field.getText(), label));
    }

    /**
     * Mật khẩu mới: 6–64 ký tự, không được toàn khoảng trắng.
     * Không cắt khoảng trắng ở hai đầu vì đó cũng là một phần của mật khẩu.
     *
     * @return mảng ký tự để nơi gọi xóa khỏi bộ nhớ sau khi dùng, null nếu không hợp lệ
     */
    public char[] newPassword(JPasswordField field, String label) {
        return check(field, () -> {
            char[] value = field.getPassword();
            boolean blank = value.length > 0;
            for (char c : value) {
                blank &= Character.isWhitespace(c) || Character.isSpaceChar(c);
            }
            if (!blank && value.length >= MIN_PASSWORD && value.length <= MAX_PASSWORD) {
                return value;
            }
            Arrays.fill(value, '\0');
            return fail(blank ? label + " không được chỉ gồm khoảng trắng" : value.length == 0 ? label + " không được để trống"
                    : label + " phải có từ " + MIN_PASSWORD + " đến " + MAX_PASSWORD + " ký tự");
        });
    }

    public String code(JTextComponent field, String label, int maxLength) {
        return check(field, () -> code(field.getText(), label, maxLength));
    }

    public String text(JTextComponent field, String label, boolean required, int maxLength) {
        return check(field, () -> text(field.getText(), label, required, maxLength));
    }

    public String personName(JTextComponent field, String label, int maxLength) {
        return check(field, () -> personName(field.getText(), label, maxLength));
    }

    public String email(JTextComponent field, String label, boolean required) {
        return check(field, () -> email(field.getText(), label, required));
    }

    public String phone(JTextComponent field, String label, boolean required) {
        return check(field, () -> phone(field.getText(), label, required));
    }

    public LocalDate date(JTextComponent field, String label, boolean required) {
        return check(field, () -> date(field.getText(), label, required));
    }

    public LocalDate birthDate(JTextComponent field, String label) {
        return check(field, () -> birthDate(field.getText(), label));
    }

    /** Chạy phép kiểm tra rồi tô viền đỏ cho ô nếu có lỗi mới, bỏ viền nếu không. */
    private <R> R check(JComponent field, Supplier<R> rule) {
        int before = errors.size();
        R value = rule.get();
        field.putClientProperty("JComponent.outline", errors.size() > before ? "error" : null);
        return value;
    }

    /** Số nguyên bắt buộc trong khoảng [min, max]. */
    public Integer integer(JTextComponent field, String label, int min, int max) {
        String value = text(field, label, true, 10);
        if (value == null) {
            return null;
        }
        if (value.matches("\\d{1,9}")) {   // không nhận "+5", tối đa 9 chữ số nên không tràn kiểu int
            int number = Integer.parseInt(value);
            if (number >= min && number <= max) {
                return number;
            }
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

    public List<String> getErrors() {
        return List.copyOf(errors);
    }

    public void throwIfInvalid() throws ValidationException {
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    /** Lỗi không gắn với ô nào trên biểu mẫu. */
    public <R> R fail(String message) {
        errors.add(message);
        return null;
    }

    private <R> R fail(JComponent field, String message) {
        field.putClientProperty("JComponent.outline", "error");
        return fail(message);
    }
}
