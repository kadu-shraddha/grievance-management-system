package com.shraddha.grievance.dto;

import java.time.LocalDateTime;

public record CommentResponse(Long id,
                              String message,
                              String userName,
                              LocalDateTime createdAt) {
}
