package com.studentmanager.model;

/** Cách gom nhóm điểm khi vẽ biểu đồ. */
public enum ScoreGroup {
    CLASS("Điểm trung bình theo lớp (thang 10)"),
    SUBJECT("Điểm trung bình theo môn (thang 10)"),
    SEMESTER("Điểm trung bình theo học kỳ (thang 10)");

    private final String label;

    ScoreGroup(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
