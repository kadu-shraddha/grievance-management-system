package com.shraddha.grievance.dto;

import com.shraddha.grievance.enums.Status;

import java.time.LocalDateTime;

public record StatusHistoryResponse(Status oldStatus,
                                    Status newStatus,
                                    String changedByName,
                                    LocalDateTime changedAt) {
}
