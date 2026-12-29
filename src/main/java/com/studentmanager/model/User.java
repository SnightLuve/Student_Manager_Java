package com.studentmanager.model;

/**
 * Tài khoản đăng nhập (bảng users). Không chứa mật khẩu.
 *
 * @param studentId sinh viên sở hữu tài khoản, chỉ có khi quyền là STUDENT, null nếu hồ sơ sinh viên đã bị xóa
 */
public record User(int userId, String username, String fullName, Role role, boolean active, String studentId) {

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public boolean isStudent() {
        return role == Role.STUDENT;
    }

    @Override
    public String toString() {
        return username + " – " + fullName;
    }
}
