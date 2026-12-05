package com.shraddha.grievance.service;

import com.shraddha.grievance.dto.CommentResponse;
import com.shraddha.grievance.entity.Complaint;
import com.shraddha.grievance.entity.ComplaintComment;
import com.shraddha.grievance.entity.User;
import com.shraddha.grievance.exception.ForbiddenException;
import com.shraddha.grievance.exception.ResourceNotFoundException;
import com.shraddha.grievance.repository.ComplaintCommentRepository;
import com.shraddha.grievance.repository.ComplaintRepository;
import com.shraddha.grievance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ComplaintCommentService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final ComplaintCommentRepository commentRepository;

    @Transactional
    public CommentResponse addComment(Long complaintId, String message, String email) {
        Complaint complaint = findComplaint(complaintId);
        User user = findUser(email);
        checkAccess(complaint, user);

        ComplaintComment comment = new ComplaintComment();
        comment.setComplaint(complaint);
        comment.setUser(user);
        comment.setMessage(message);

        ComplaintComment saved = commentRepository.save(comment);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> getComments(Long complaintId, String email) {
        Complaint complaint = findComplaint(complaintId);
        User user = findUser(email);
        checkAccess(complaint, user);

        return commentRepository.findByComplaintIdOrderByCreatedAtAsc(complaintId).stream()
                .map(this::toResponse)
                .toList();
    }

    private Complaint findComplaint(Long complaintId) {
        return complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Complaint not found with id: " + complaintId));
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void checkAccess(Complaint complaint, User user) {
        boolean allowed = switch (user.getRole()) {
            case ADMIN -> true;
            case OFFICER -> complaint.getAssignedOfficer() != null
                    && complaint.getAssignedOfficer().getId().equals(user.getId());
            case CITIZEN -> complaint.getCitizen().getId().equals(user.getId());
        };
        if (!allowed) {
            throw new ForbiddenException("You cannot access this complaint");
        }
    }

    private CommentResponse toResponse(ComplaintComment c) {
        return new CommentResponse(
                c.getId(),
                c.getMessage(),
                c.getUser().getName(),
                c.getCreatedAt());
    }
}