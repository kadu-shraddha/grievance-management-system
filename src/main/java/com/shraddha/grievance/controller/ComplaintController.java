package com.shraddha.grievance.controller;

import com.shraddha.grievance.dto.*;
import com.shraddha.grievance.enums.Status;
import com.shraddha.grievance.service.ComplaintService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


@RestController
    @RequestMapping("/api/complaints")
    @RequiredArgsConstructor
    public class ComplaintController {

        private final ComplaintService complaintService;

        @PostMapping
        public ResponseEntity<ComplaintResponse> create(@Valid @RequestBody ComplaintRequest request,
                                                        Authentication authentication) {
            ComplaintResponse response = complaintService.create(request, authentication.getName());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }
        @GetMapping("/my")
        public PageResponse<ComplaintResponse> myComplaints(
                Authentication authentication,
                @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
            return complaintService.getMyComplaints(authentication.getName(), pageable);
        }


    @GetMapping
    public PageResponse<ComplaintResponse> getAll(
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) Long categoryId,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return complaintService.search(status, categoryId, pageable);
    }
    @PutMapping("/{id}/assign")
    public ComplaintResponse assign(@PathVariable Long id,
                                    @Valid @RequestBody AssignRequest request) {
        return complaintService.assign(id, request.officerId());
    }
    @PatchMapping ("/{id}/status")
    public ComplaintResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request,Authentication authentication){
    return complaintService.updateStatus(id,request.status(),authentication.getName());
    }
}


