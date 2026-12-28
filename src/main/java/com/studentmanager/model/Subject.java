package com.studentmanager.model;

/** Môn học (bảng subjects). */
public record Subject(String subjectId, String subjectName, int credits,
                      int attendanceWeight, int midtermWeight) {

    /** Hệ số cuối kỳ là phần còn lại nên không lưu trong CSDL. */
    public int finalWeight() {
        return 100 - attendanceWeight - midtermWeight;
    }

    @Override
    public String toString() {
        return subjectId + " – " + subjectName;
    }
}
