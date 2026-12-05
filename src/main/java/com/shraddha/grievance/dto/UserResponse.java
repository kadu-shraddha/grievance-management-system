package com.shraddha.grievance.dto;

import com.shraddha.grievance.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserResponse(Long id, String name,  String email, Role role) {
}
