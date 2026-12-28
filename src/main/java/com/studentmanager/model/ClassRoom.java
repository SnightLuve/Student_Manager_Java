package com.studentmanager.model;

/** Lớp (bảng classes). facultyName lấy từ bảng faculties để hiển thị. */
public record ClassRoom(String classId, String className, int courseYear,
                        String facultyId, String facultyName) {

    @Override
    public String toString() {
        return classId + " – " + className;
    }
}
