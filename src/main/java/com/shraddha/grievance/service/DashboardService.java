package com.shraddha.grievance.service;

import com.shraddha.grievance.dto.CountResponse;
import com.shraddha.grievance.dto.DashboardSummary;
import com.shraddha.grievance.enums.Status;
import com.shraddha.grievance.repository.ComplaintRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ComplaintRepository complaintRepository;

    @Transactional(readOnly = true)
    public DashboardSummary getSummary() {
        return new DashboardSummary(
                complaintRepository.count(),
                complaintRepository.countByStatus(Status.OPEN),
                complaintRepository.countByStatus(Status.IN_PROGRESS),
                complaintRepository.countByStatus(Status.RESOLVED),
                complaintRepository.countByStatus(Status.REJECTED));
    }

    @Transactional(readOnly = true)
    public List<CountResponse> getByCategory() {
        return complaintRepository.countByCategory();
    }

    @Transactional(readOnly = true)
    public List<CountResponse> getByArea() {
        return complaintRepository.countByArea();
    }
}