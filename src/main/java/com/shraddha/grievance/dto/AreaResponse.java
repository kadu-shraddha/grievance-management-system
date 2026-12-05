package com.shraddha.grievance.dto;

import jakarta.persistence.criteria.CriteriaBuilder;

public record AreaResponse(

        Long ID,
        String name,
        Integer pincode


) {
}
