package com.shraddha.grievance.dto;

import com.shraddha.grievance.enums.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ComplaintRequest(
        @NotBlank String title,
        @NotBlank String description,
        @NotNull Long categoryId,
        Long areaId,
        Priority priority,
        String address
)  {
}
