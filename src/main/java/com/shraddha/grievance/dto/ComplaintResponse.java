package com.shraddha.grievance.dto;

import com.shraddha.grievance.enums.Priority;
import com.shraddha.grievance.enums.Status;

import java.time.LocalDateTime;

public record ComplaintResponse(Long id,
                                String title,
                                String description,
                                Status status,
                                Priority priority,
                                String categoryName,
                                String areaName,
                                String citizenName,
                                String assignedOfficerName,
                                String address,
                                LocalDateTime createdAt) {
}
