package com.shraddha.grievance.dto;

import jakarta.validation.constraints.NotNull;

public record AssignRequest(@NotNull Long officerId) {
}
