package com.studentmanager.model;

/** Lớp học (bảng classes). Đặt tên ClassRoom để tránh trùng với java.lang.Class. */
public class ClassRoom {

    private String classId;
    private String className;
    private int courseYear;
    private String facultyId;
    private String facultyName; // chỉ để hiển thị (JOIN từ bảng faculties)

    public ClassRoom() {
    }

    public ClassRoom(String classId, String className, int courseYear, String facultyId) {
        this.classId = classId;
        this.className = className;
        this.courseYear = courseYear;
        this.facultyId = facultyId;
    }

    public String getClassId() { return classId; }
    public void setClassId(String classId) { this.classId = classId; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public int getCourseYear() { return courseYear; }
    public void setCourseYear(int courseYear) { this.courseYear = courseYear; }

    public String getFacultyId() { return facultyId; }
    public void setFacultyId(String facultyId) { this.facultyId = facultyId; }

    public String getFacultyName() { return facultyName; }
    public void setFacultyName(String facultyName) { this.facultyName = facultyName; }

    /** Dùng để hiển thị trong JComboBox. */
    @Override
    public String toString() {
        return classId + " - " + className;
    }
}
