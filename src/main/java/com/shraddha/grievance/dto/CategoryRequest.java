package com.shraddha.grievance.dto;

import jakarta.validation.constraints.NotBlank;

public record CategoryRequest(

    @NotBlank(message ="Category name cannot")
     String name,
      Long id,
     String department
    ) {

    }

