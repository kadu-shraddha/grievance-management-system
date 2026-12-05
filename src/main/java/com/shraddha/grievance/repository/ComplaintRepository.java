package com.shraddha.grievance.repository;

import com.shraddha.grievance.dto.CountResponse;
import com.shraddha.grievance.entity.Complaint;
import com.shraddha.grievance.enums.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    Page<Complaint> findByCitizenEmail(String email, Pageable pageable);

    @Query("SELECT c FROM Complaint c " +
            "WHERE (:status IS NULL OR c.status = :status) " +
            "AND (:categoryId IS NULL OR c.category.id = :categoryId)")
    Page<Complaint> search(@Param("status") Status status,
                           @Param("categoryId") Long categoryId,
                           Pageable pageable);

    long countByStatus(Status status);

    @Query("SELECT new com.shraddha.grievance.dto.CountResponse(cat.name, COUNT(c)) " +
            "FROM Complaint c JOIN c.category cat GROUP BY cat.name")
    List<CountResponse> countByCategory();

    @Query("SELECT new com.shraddha.grievance.dto.CountResponse(a.name, COUNT(c)) " +
            "FROM Complaint c JOIN c.area a GROUP BY a.name")
    List<CountResponse> countByArea();
}