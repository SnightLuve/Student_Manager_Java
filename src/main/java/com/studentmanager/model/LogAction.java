package com.studentmanager.model;

/** Loại thao tác được ghi vào nhật ký. Tên hằng số chính là giá trị lưu ở cột activity_logs.action. */
public enum LogAction {
    LOGIN("Đăng nhập"),
    LOGOUT("Đăng xuất"),
    INSERT("Thêm"),
    UPDATE("Sửa"),
    DELETE("Xóa"),
    IMPORT("Nhập Excel"),
    LOCK("Khóa tài khoản"),
    UNLOCK("Mở khóa tài khoản"),
    CHANGE_PASSWORD("Đổi mật khẩu"),
    RESET_PASSWORD("Đặt lại mật khẩu"),
    BACKUP("Sao lưu"),
    RESTORE("Phục hồi");

    private final String label;

    LogAction(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }

    /** Tên hiển thị của một giá trị đọc từ CSDL. Giá trị lạ thì giữ nguyên, để một dòng lỗi không làm hỏng cả bảng. */
    public static String labelOf(String code) {
        for (LogAction action : values()) {
            if (action.name().equals(code)) {
                return action.label;
            }
        }
        return code;
    }
}
