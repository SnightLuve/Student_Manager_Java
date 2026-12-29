package com.studentmanager.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Môn học (bảng subjects). */
public record Subject(String subjectId, String subjectName, int credits,
                      int attendanceWeight, int midtermWeight) {

    /** Hệ số cuối kỳ là phần còn lại nên không lưu trong CSDL. */
    public int finalWeight() {
        return 100 - attendanceWeight - midtermWeight;
    }

    /**
     * Điểm tổng kết thang 10, làm tròn 1 chữ số. Chỉ dùng để xem trước khi nhập điểm:
     * giá trị chính thức do view vw_score_details tính, hai nơi phải dùng cùng công thức.
     *
     * @return null nếu còn thiếu điểm thành phần
     */
    public BigDecimal totalScore(BigDecimal attendance, BigDecimal midterm, BigDecimal finalScore) {
        if (attendance == null || midterm == null || finalScore == null) {
            return null;
        }
        return attendance.multiply(BigDecimal.valueOf(attendanceWeight))
                .add(midterm.multiply(BigDecimal.valueOf(midtermWeight)))
                .add(finalScore.multiply(BigDecimal.valueOf(finalWeight())))
                .divide(BigDecimal.valueOf(100), 1, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return subjectId + " – " + subjectName;
    }
}
