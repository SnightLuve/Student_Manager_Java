package com.studentmanager.model;

/** Trạng thái sinh viên, trùng với CHECK trong bảng students. */
public enum StudentStatus {
    STUDYING("Đang học"),
    PAUSED("Bảo lưu"),
    GRADUATED("Đã tốt nghiệp"),
    DROPPED("Thôi học");

    private final String label;

    StudentStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
