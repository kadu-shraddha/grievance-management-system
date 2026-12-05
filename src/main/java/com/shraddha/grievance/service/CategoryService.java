package com.shraddha.grievance.service;

import com.shraddha.grievance.dto.AreaRequest;
import com.shraddha.grievance.dto.AreaResponse;
import com.shraddha.grievance.dto.CategoryRequest;
import com.shraddha.grievance.dto.CategoryResponse;
import com.shraddha.grievance.entity.Area;
import com.shraddha.grievance.entity.Category;
import com.shraddha.grievance.exception.ResourceNotFoundException;
import com.shraddha.grievance.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor

public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryResponse create (CategoryRequest request){
        Category category =new Category();
        category.setName(request.name());
        category.setDepartment(request.department());
        Category saved=categoryRepository.save(category);
        return toResponse(saved);
    }
    public List<CategoryResponse> getAll(){
        List<Category> categories=categoryRepository.findAll();
        List<CategoryResponse>responses=new ArrayList<>();
        for(Category category:categories) {
            responses.add(toResponse(category));
        }
        return responses;
    }
    public CategoryResponse getById(Long id){
        Category category=categoryRepository.findById(id)
                .orElseThrow(() ->new ResourceNotFoundException("Area not found with id:"+id));
        return toResponse(category);
    }
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Area not found with id: " + id));
        category.setName(request.name());
        category.setDepartment(request.department());
        Category saved = categoryRepository.save(category);
        return toResponse(saved);
    }
    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Area not found with id: " + id);
        }
        categoryRepository.deleteById(id);
    }
    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getDepartment());
    }
}
