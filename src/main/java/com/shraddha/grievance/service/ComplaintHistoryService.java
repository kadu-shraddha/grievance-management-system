package com.shraddha.grievance.service;

import com.shraddha.grievance.dto.StatusHistoryResponse;
import com.shraddha.grievance.entity.Complaint;
import com.shraddha.grievance.entity.User;
import com.shraddha.grievance.exception.ForbiddenException;
import com.shraddha.grievance.exception.ResourceNotFoundException;
import com.shraddha.grievance.repository.ComplaintRepository;
import com.shraddha.grievance.repository.ComplaintStatusHistoryRepository;
import com.shraddha.grievance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ComplaintHistoryService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final ComplaintStatusHistoryRepository historyRepository;

    @Transactional(readOnly = true)
    public List<StatusHistoryResponse> getHistory(Long complaintId, String email) {

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Complaint not found with id: " + complaintId));

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        boolean allowed = switch (user.getRole()) {
            case ADMIN -> true;
            case OFFICER -> complaint.getAssignedOfficer() != null
                    && complaint.getAssignedOfficer().getId().equals(user.getId());
            case CITIZEN -> complaint.getCitizen().getId().equals(user.getId());
        };

        if (!allowed) {
            throw new ForbiddenException("You cannot view this complaint's history");
        }

        return historyRepository.findByComplaintIdOrderByChangedAtAsc(complaintId).stream()
                .map(h -> new StatusHistoryResponse(
                        h.getOldStatus(),
                        h.getNewStatus(),
                        h.getChangedBy().getName(),
                        h.getChangedAt()))
                .toList();
    }
}