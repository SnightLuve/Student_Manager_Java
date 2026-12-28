package com.studentmanager.model;

import java.time.LocalDate;

/** Sinh viên (bảng students). Ảnh được đọc riêng khi cần nên không nằm ở đây. */
public record Student(String studentId, String fullName, String gender, LocalDate dateOfBirth,
                      String email, String phone, String address,
                      StudentStatus status, String classId) {

    /** Độ dài tối đa, trùng với các cột trong bảng students. */
    public static final int MAX_ID = 15;
    public static final int MAX_NAME = 100;
    public static final int MAX_ADDRESS = 200;

    @Override
    public String toString() {
        return studentId + " – " + fullName;
    }
}
