package com.shraddha.grievance.repository;


import com.shraddha.grievance.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category,Long> {
}
