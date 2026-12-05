package com.shraddha.grievance.controller;

import com.shraddha.grievance.dto.StatusHistoryResponse;
import com.shraddha.grievance.service.ComplaintHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/complaints")
@RequiredArgsConstructor
public class ComplaintHistoryController {

    private final ComplaintHistoryService historyService;

    @GetMapping("/{id}/history")
    public List<StatusHistoryResponse> getHistory(@PathVariable Long id,
                                                  Authentication authentication) {
        return historyService.getHistory(id, authentication.getName());
    }
}