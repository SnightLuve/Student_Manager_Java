package com.studentmanager.util;

import java.awt.Component;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/** Gom các hộp thoại JOptionPane và chuyển lỗi SQL thành thông báo dễ hiểu. */
public final class MessageUtil {

    private static final String TITLE = "Quản lý sinh viên";

    // Mã lỗi SQL Server thường gặp
    private static final int ERR_PK_VIOLATION = 2627;        // trùng PRIMARY KEY / UNIQUE constraint
    private static final int ERR_UNIQUE_INDEX = 2601;        // trùng UNIQUE INDEX
    private static final int ERR_CONSTRAINT_CONFLICT = 547;  // vi phạm FOREIGN KEY hoặc CHECK
    private static final int ERR_LOGIN_FAILED = 18456;       // sai tài khoản/mật khẩu SQL Server
    private static final int ERR_CANNOT_OPEN_DB = 4060;      // CSDL chưa tồn tại

    private MessageUtil() {
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, TITLE, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void warning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, TITLE, JOptionPane.WARNING_MESSAGE);
    }

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, TITLE, JOptionPane.ERROR_MESSAGE);
    }

    /** Hộp thoại xác nhận Có/Không. Trả về true nếu người dùng chọn Có. */
    public static boolean confirm(Component parent, String message) {
        Object[] options = {"Có", "Không"};
        int choice = JOptionPane.showOptionDialog(parent, message, "Xác nhận",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[1]);
        return choice == JOptionPane.YES_OPTION;
    }

    /** Hiển thị lỗi dữ liệu nhập và đặt focus vào ô bị lỗi. */
    public static void showValidation(Component parent, ValidationException e) {
        warning(parent, e.getMessage());
        if (e.getField() != null) {
            e.getField().requestFocusInWindow();
        }
    }

    /**
     * Hiển thị lỗi SQL dưới dạng thông báo thân thiện.
     *
     * @param action mô tả thao tác đang làm, ví dụ "thêm sinh viên"
     */
    public static void showDbError(Component parent, SQLException e, String action) {
        error(parent, "Lỗi khi " + action + ":\n" + translate(e));
        e.printStackTrace();
    }

    public static String translate(SQLException e) {
        String msg = e.getMessage() == null ? "" : e.getMessage();
        switch (e.getErrorCode()) {
            case ERR_PK_VIOLATION:
            case ERR_UNIQUE_INDEX:
                return "Dữ liệu bị trùng (mã hoặc giá trị duy nhất đã tồn tại).";
            case ERR_CONSTRAINT_CONFLICT:
                // Lỗi 547 dùng chung cho khóa ngoại và CHECK: phân biệt qua nội dung thông báo
                if (msg.contains("REFERENCE constraint")) {
                    return "Không thể xóa vì bản ghi đang được dữ liệu khác sử dụng.";
                }
                if (msg.contains("FOREIGN KEY constraint")) {
                    return "Dữ liệu tham chiếu không tồn tại.";
                }
                return "Giá trị không thỏa ràng buộc của CSDL.";
            case ERR_LOGIN_FAILED:
                return "Sai tài khoản hoặc mật khẩu SQL Server trong db.properties.";
            case ERR_CANNOT_OPEN_DB:
                return "Chưa có CSDL. Hãy chạy file database/schema.sql trước.";
            default:
                break;
        }
        String state = e.getSQLState();
        if (state != null && state.startsWith("08")) {
            return "Không kết nối được cơ sở dữ liệu. Hãy kiểm tra SQL Server đã chạy, đã bật TCP/IP "
                    + "và cấu hình trong db.properties.";
        }
        return msg;
    }
}
