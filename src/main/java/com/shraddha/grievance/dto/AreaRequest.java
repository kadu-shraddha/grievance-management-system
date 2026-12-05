package com.shraddha.grievance.dto;

import jakarta.validation.constraints.NotBlank;

public record AreaRequest(
        @NotBlank String name,
          Integer pincode)
{
}
