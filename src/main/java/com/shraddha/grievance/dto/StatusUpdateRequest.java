package com.shraddha.grievance.dto;

import com.shraddha.grievance.enums.Status;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(
@NotNull Status status)
{
}
