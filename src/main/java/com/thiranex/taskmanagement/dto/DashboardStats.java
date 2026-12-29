package com.thiranex.taskmanagement.dto;

/**
 * Aggregated metrics displayed on the dashboard summary cards.
 */
public record DashboardStats(
        long total,
        long completed,
        long pending,
        long inProgress,
        long highPriorityActive,
        long overdue,
        int completionPercent
) {
    public long activeCount() {
        return pending + inProgress;
    }
}
