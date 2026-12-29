package com.studentmanager.model;

import java.math.BigDecimal;

/**
 * Một dòng điểm (view vw_score_details).
 * Ba điểm thành phần là null khi chưa nhập. totalScore, letterGrade và gradePoint do view tính,
 * là null khi chưa đủ ba điểm thành phần.
 */
public record Score(String studentId, String fullName, String classId,
                    String subjectId, String subjectName, int credits,
                    String semesterId, String semesterName,
                    BigDecimal attendanceScore, BigDecimal midtermScore, BigDecimal finalScore,
                    BigDecimal totalScore, String letterGrade, Integer gradePoint) {

    /** Điểm chữ của một điểm tổng kết, cùng thang với view. Chỉ dùng để xem trước khi chưa lưu. */
    public static String letterOf(BigDecimal totalScore) {
        double total = totalScore.doubleValue();
        if (total >= 8.5) {
            return "A";
        } else if (total >= 7.0) {
            return "B";
        } else if (total >= 5.5) {
            return "C";
        }
        return total >= 4.0 ? "D" : "F";
    }

    @Override
    public String toString() {
        return "điểm " + subjectName + " của " + studentId + " (" + semesterName + ")";
    }
}
