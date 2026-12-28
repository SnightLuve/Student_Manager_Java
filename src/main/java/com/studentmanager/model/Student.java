package com.studentmanager.model;

import java.time.LocalDate;

/** Sinh viên (bảng students). Ảnh được đọc riêng khi cần nên không nằm ở đây. */
public record Student(String studentId, String fullName, String gender, LocalDate dateOfBirth,
                      String email, String phone, String address,
                      StudentStatus status, String classId) {

    @Override
    public String toString() {
        return studentId + " – " + fullName;
    }
}
