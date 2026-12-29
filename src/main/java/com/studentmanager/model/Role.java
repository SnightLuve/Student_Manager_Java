package com.studentmanager.model;

/** Quyền của tài khoản, trùng với CHECK trong bảng users. */
public enum Role {
    ADMIN("Quản trị"),
    USER("Người dùng"),
    STUDENT("Sinh viên");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
