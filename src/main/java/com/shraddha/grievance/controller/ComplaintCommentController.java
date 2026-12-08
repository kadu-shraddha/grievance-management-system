package com.shraddha.grievance.controller;

import com.shraddha.grievance.dto.CommentRequest;
import com.shraddha.grievance.dto.CommentResponse;
import com.shraddha.grievance.service.ComplaintCommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/complaints")
@RequiredArgsConstructor
public class ComplaintCommentController {

    private final ComplaintCommentService commentService;

    @PostMapping("/{id}/comments")
    public ResponseEntity<CommentResponse> addComment(@PathVariable Long id,
                                                      @Valid @RequestBody CommentRequest request,
                                                      Authentication authentication) {
        CommentResponse response = commentService.addComment(id, request.message(), authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}/comments")
    public List<CommentResponse> getComments(@PathVariable Long id,
                                             Authentication authentication) {
        return commentService.getComments(id, authentication.getName());
    }
}