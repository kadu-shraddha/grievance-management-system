package com.shraddha.grievance.dto;

public record DashboardSummary(long total,
                               long open,
                               long inProgress,
                               long resolved,
                               long rejected) {
}
