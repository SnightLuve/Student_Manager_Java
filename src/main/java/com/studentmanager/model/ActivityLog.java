package com.studentmanager.model;

import java.time.LocalDateTime;

/** Một dòng nhật ký thao tác (bảng activity_logs). */
public record ActivityLog(long logId, String username, String action,
                          String tableName, String recordId, LocalDateTime createdAt) {
}
