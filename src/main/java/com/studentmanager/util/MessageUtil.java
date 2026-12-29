package com.studentmanager.util;

import java.awt.Component;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;

/** Hộp thoại dùng chung và phần dịch lỗi SQL Server sang tiếng Việt. */
public final class MessageUtil {

    private static final Logger LOGGER = Logger.getLogger(MessageUtil.class.getName());

    private MessageUtil() {
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void warning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Lưu ý", JOptionPane.WARNING_MESSAGE);
    }

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    /** Lỗi khi ghi file. Trên Windows, lỗi hay gặp nhất là file đang mở trong Excel. */
    public static void fileError(Component parent, IOException e) {
        LOGGER.log(Level.WARNING, "Không ghi được file", e);
        error(parent, "Không lưu được file. Nếu file đang mở trong chương trình khác, hãy đóng lại rồi thử lại.");
    }

    public static void validation(Component parent, ValidationException e) {
        JOptionPane.showMessageDialog(parent, "Vui lòng sửa các lỗi sau:\n\n• " + String.join("\n• ", e.getErrors()),
                "Dữ liệu chưa hợp lệ", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Hỏi trước khi làm một việc có ảnh hưởng lớn. Nút mặc định là Hủy để tránh bấm nhầm.
     *
     * @param action chữ trên nút đồng ý, ví dụ "Khóa"
     */
    public static boolean confirm(Component parent, String message, String action) {
        Object[] options = {action, "Hủy"};
        return JOptionPane.showOptionDialog(parent, message, "Xác nhận", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE, null, options, options[1]) == 0;
    }

    /** Hỏi trước khi xóa. Nút mặc định là Hủy để tránh bấm nhầm. */
    public static boolean confirmDelete(Component parent, String message) {
        Object[] options = {"Xóa", "Hủy"};
        return JOptionPane.showOptionDialog(parent, message, "Xác nhận xóa", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE, null, options, options[1]) == 0;
    }

    public static void dbError(Component parent, SQLException e) {
        if (isUserError(e)) {
            LOGGER.info(() -> "SQL Server từ chối thao tác, mã " + e.getErrorCode() + ": " + e.getMessage());
        } else {
            LOGGER.log(Level.WARNING, "Lỗi CSDL, mã " + e.getErrorCode(), e);
        }
        error(parent, translate(e));
    }

    /**
     * Lỗi do dữ liệu người dùng nhập (trùng, vi phạm ràng buộc, quá dài). Đã có hộp thoại báo nên
     * chỉ ghi một dòng log; các lỗi khác ghi đầy đủ để dò nguyên nhân.
     */
    static boolean isUserError(SQLException e) {
        return switch (e.getErrorCode()) {
            case 2627, 2601, 547, 2628, 8152 -> true;
            default -> false;
        };
    }

    /** Tên ràng buộc trong thông báo của SQL Server cho biết ô nào bị trùng. */
    private static String duplicateMessage(String detail) {
        if (detail.contains("UX_students_email")) {
            return "Email này đã được sinh viên khác sử dụng.";
        }
        if (detail.contains("UQ_users_username")) {
            return "Tên đăng nhập này đã tồn tại.";
        }
        if (detail.contains("UX_users_student")) {
            return "Sinh viên này đã có tài khoản khác.";
        }
        if (detail.contains("PK_scores")) {
            return "Sinh viên này đã có điểm môn này trong học kỳ đã chọn.\nHãy tìm dòng điểm đó trong bảng để sửa.";
        }
        if (detail.contains("'UQ_")) {
            return "Tên này đã tồn tại.";
        }
        return detail.contains("'PK_") ? "Mã này đã tồn tại." : "Dữ liệu này đã tồn tại.";
    }

    /** Đổi mã lỗi của SQL Server thành câu người dùng hiểu được. */
    static String translate(SQLException e) {
        if (e instanceof DBConnection.ConfigException) {
            return e.getMessage();
        }
        String detail = String.valueOf(e.getMessage());
        switch (e.getErrorCode()) {
            case 2627, 2601:
                return duplicateMessage(detail);
            case 547:
                return detail.contains("REFERENCE constraint")
                        ? "Không xóa được vì đang có dữ liệu khác sử dụng mục này."
                        : "Dữ liệu không thỏa ràng buộc của cơ sở dữ liệu.";
            case 2628, 8152:
                return "Có dữ liệu dài quá quy định.";
            case 262, 3110:
                return "Tài khoản SQL Server trong db.properties không có quyền sao lưu hoặc phục hồi.";
            case 3201, 3241, 3189, 3183:
                return "SQL Server không đọc hoặc ghi được file sao lưu, file có thể đã hỏng hoặc bị xóa.";
            case 207, 208:
                return "CSDL đang là bản cũ, thiếu bảng hoặc cột mà chương trình cần.\n"
                        + "Hãy chạy file database/upgrade_student_role.sql để nâng cấp mà vẫn giữ dữ liệu.";
            case 50000:
                return detail;
            case 18456:
                return "Sai tài khoản hoặc mật khẩu SQL Server trong file db.properties.";
            case 4060:
                return "Chưa có CSDL student_manager. Hãy chạy file database/schema.sql trước.";
            default:
                String state = e.getSQLState();
                return state != null && state.startsWith("08")
                        ? "Không kết nối được SQL Server.\nHãy kiểm tra dịch vụ SQL Server, TCP/IP và cổng trong db.properties."
                        : "Có lỗi khi truy vấn cơ sở dữ liệu:\n" + detail;
        }
    }
}
