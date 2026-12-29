package com.studentmanager.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Dữ liệu của một phiếu điểm.
 *
 * @param scores xếp theo học kỳ từ cũ đến mới, gồm cả môn chưa đủ điểm
 */
public record Transcript(String studentId, String fullName, LocalDate dateOfBirth,
                         String classId, String className, String facultyName, List<Score> scores) {

    /**
     * Kết quả gộp của nhiều môn, chỉ tính các môn đã đủ điểm.
     *
     * @param gpa điểm trung bình thang 4 theo trọng số tín chỉ, null nếu chưa có môn nào đủ điểm
     */
    public record Average(int credits, int passedCredits, BigDecimal gpa) {
    }

    /** Điểm của từng học kỳ, giữ nguyên thứ tự thời gian. Khóa là tên học kỳ. */
    public Map<String, List<Score>> bySemester() {
        Map<String, List<Score>> result = new LinkedHashMap<>();
        for (Score score : scores) {
            result.computeIfAbsent(score.semesterName(), name -> new ArrayList<>()).add(score);
        }
        return result;
    }

    /** Cùng cách tính với view vw_semester_gpa. */
    public static Average average(Collection<Score> scores) {
        int credits = 0;
        int passed = 0;
        int points = 0;
        for (Score score : scores) {
            if (score.gradePoint() != null) {
                credits += score.credits();
                points += score.gradePoint() * score.credits();
                passed += score.gradePoint() > 0 ? score.credits() : 0;
            }
        }
        BigDecimal gpa = credits == 0 ? null
                : BigDecimal.valueOf(points).divide(BigDecimal.valueOf(credits), 2, RoundingMode.HALF_UP);
        return new Average(credits, passed, gpa);
    }

    /** Kết quả tích lũy: môn học lại nhiều lần chỉ tính một lần, lấy lần có điểm tổng kết cao nhất. */
    public Average cumulative() {
        Map<String, Score> best = new LinkedHashMap<>();
        for (Score score : scores) {
            if (score.totalScore() != null) {
                best.merge(score.subjectId(), score,
                        (a, b) -> b.totalScore().compareTo(a.totalScore()) > 0 ? b : a);
            }
        }
        return average(best.values());
    }
}
