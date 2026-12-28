package com.studentmanager.model;

/** Tài khoản đăng nhập (bảng users). Không chứa mật khẩu. */
public record User(int userId, String username, String fullName, Role role, boolean active) {

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
