package com.studentmanager.model;

/** Khoa (bảng faculties). */
public record Faculty(String facultyId, String facultyName, String phone) {

    /** Chuỗi hiển thị trong JComboBox. */
    @Override
    public String toString() {
        return facultyId + " – " + facultyName;
    }
}
