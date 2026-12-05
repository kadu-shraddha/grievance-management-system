package com.shraddha.grievance.controller;

import com.shraddha.grievance.dto.AreaRequest;
import com.shraddha.grievance.dto.AreaResponse;
import com.shraddha.grievance.service.AreaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
@RequestMapping("/api/areas")
@RequiredArgsConstructor

public class AreaController {
    private  final AreaService areaService;
    @PostMapping
    public ResponseEntity<AreaResponse>create(@Valid @RequestBody AreaRequest request){
        AreaResponse response=areaService.create(request);
        return  ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping
    public List<AreaResponse> getAll(){
       return  areaService.getAll();
    }
    @GetMapping("/{id}")
    public  AreaResponse getById(@PathVariable Long id){
        return  areaService.getById(id);
    }
    @PutMapping("/{id}")
    public  AreaResponse update(@PathVariable Long id, @Valid @RequestBody AreaRequest request){
        return  areaService.update(id,request);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void>delete(@PathVariable Long id){
        areaService.delete(id);
        return  ResponseEntity.noContent().build();
    }
}
