package com.shraddha.grievance.dto;

import com.shraddha.grievance.enums.Role;

public record LoginResponse(String token, String email, Role role) {
}
