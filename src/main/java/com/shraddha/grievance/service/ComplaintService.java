package com.shraddha.grievance.service;

import com.shraddha.grievance.dto.ComplaintRequest;
import com.shraddha.grievance.dto.ComplaintResponse;
import com.shraddha.grievance.dto.PageResponse;
import com.shraddha.grievance.entity.Area;
import com.shraddha.grievance.entity.Category;
import com.shraddha.grievance.entity.Complaint;
import com.shraddha.grievance.entity.ComplaintStatusHistory;
import com.shraddha.grievance.entity.User;
import com.shraddha.grievance.enums.Role;
import com.shraddha.grievance.enums.Status;
import com.shraddha.grievance.exception.BadRequestException;
import com.shraddha.grievance.exception.ForbiddenException;
import com.shraddha.grievance.exception.ResourceNotFoundException;
import com.shraddha.grievance.repository.AreaRepository;
import com.shraddha.grievance.repository.CategoryRepository;
import com.shraddha.grievance.repository.ComplaintRepository;
import com.shraddha.grievance.repository.ComplaintStatusHistoryRepository;
import com.shraddha.grievance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final CategoryRepository categoryRepository;
    private final AreaRepository areaRepository;
    private final UserRepository userRepository;
    private final ComplaintStatusHistoryRepository historyRepository;

    public ComplaintResponse create(ComplaintRequest request, String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with id: " + request.categoryId()));

        Area area = null;
        if (request.areaId() != null) {
            area = areaRepository.findById(request.areaId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Area not found with id: " + request.areaId()));
        }

        Complaint complaint = new Complaint();
        complaint.setTitle(request.title());
        complaint.setDescription(request.description());
        complaint.setCategory(category);
        complaint.setArea(area);
        complaint.setCitizen(citizen);
        complaint.setAddress(request.address());
        if (request.priority() != null) {
            complaint.setPriority(request.priority());
        }

        Complaint saved = complaintRepository.save(complaint);
        return toResponse(saved);
    }

    public PageResponse<ComplaintResponse> getMyComplaints(String email, Pageable pageable) {
        Page<Complaint> page = complaintRepository.findByCitizenEmail(email, pageable);
        return toPageResponse(page);
    }

    public PageResponse<ComplaintResponse> search(Status status, Long categoryId, Pageable pageable) {
        Page<Complaint> page = complaintRepository.search(status, categoryId, pageable);
        return toPageResponse(page);
    }

    public ComplaintResponse assign(Long complaintId, Long officerId) {

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Complaint not found with id: " + complaintId));

        User officer = userRepository.findById(officerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + officerId));

        if (officer.getRole() != Role.OFFICER) {
            throw new BadRequestException("User is not an officer");
        }

        complaint.setAssignedOfficer(officer);
        Complaint saved = complaintRepository.save(complaint);
        return toResponse(saved);
    }

    @Transactional
    public ComplaintResponse updateStatus(Long complaintId, Status newStatus, String email) {

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Complaint not found with id: " + complaintId));

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getRole() == Role.OFFICER) {
            User assigned = complaint.getAssignedOfficer();
            if (assigned == null || !assigned.getId().equals(user.getId())) {
                throw new ForbiddenException("This complaint is not assigned to you");
            }
        }

        if (!isAllowedTransition(complaint.getStatus(), newStatus)) {
            throw new BadRequestException(
                    "Cannot change status from " + complaint.getStatus() + " to " + newStatus);
        }

        Status oldStatus = complaint.getStatus();
        complaint.setStatus(newStatus);
        if (newStatus == Status.RESOLVED) {
            complaint.setResolvedAt(LocalDateTime.now());
        }

        Complaint saved = complaintRepository.save(complaint);

        ComplaintStatusHistory history = new ComplaintStatusHistory();
        history.setComplaint(saved);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setChangedBy(user);
        historyRepository.save(history);

        return toResponse(saved);
    }

    private boolean isAllowedTransition(Status from, Status to) {
        return switch (from) {
            case OPEN -> to == Status.IN_PROGRESS || to == Status.REJECTED;
            case IN_PROGRESS -> to == Status.RESOLVED || to == Status.REJECTED;
            case RESOLVED, REJECTED -> false;
        };
    }

    private PageResponse<ComplaintResponse> toPageResponse(Page<Complaint> page) {
        List<ComplaintResponse> content = page.getContent().stream()
                .map(this::toResponse)
                .toList();

        return new PageResponse<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }

    private ComplaintResponse toResponse(Complaint c) {
        return new ComplaintResponse(
                c.getId(),
                c.getTitle(),
                c.getDescription(),
                c.getStatus(),
                c.getPriority(),
                c.getCategory().getName(),
                c.getArea() != null ? c.getArea().getName() : null,
                c.getCitizen().getName(),
                c.getAssignedOfficer() != null ? c.getAssignedOfficer().getName() : null,
                c.getAddress(),
                c.getCreatedAt());
    }
}