package com.studentmanager.model;

/** Khoảng thời gian để lọc nhật ký, tính cả hôm nay. */
public enum LogPeriod {
    TODAY("Hôm nay", 0),
    WEEK("7 ngày qua", 6),
    MONTH("30 ngày qua", 29);

    private final String label;
    private final int daysBack;

    LogPeriod(String label, int daysBack) {
        this.label = label;
        this.daysBack = daysBack;
    }

    /** Ngày bắt đầu cách hôm nay bao nhiêu ngày. */
    public int daysBack() {
        return daysBack;
    }

    @Override
    public String toString() {
        return label;
    }
}
