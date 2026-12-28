package com.studentmanager.model;

import java.math.BigDecimal;

/** Điểm của một sinh viên cho một môn trong một học kỳ (bảng scores). */
public class Score {

    private String studentId;
    private String subjectId;
    private String semester;
    private BigDecimal score;

    // Các trường chỉ để hiển thị (JOIN)
    private String studentName;
    private String subjectName;

    public Score() {
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getSubjectId() { return subjectId; }
    public void setSubjectId(String subjectId) { this.subjectId = subjectId; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
}
