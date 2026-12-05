package com.shraddha.grievance.service;

import com.shraddha.grievance.dto.AreaRequest;
import com.shraddha.grievance.dto.AreaResponse;
import com.shraddha.grievance.entity.Area;
import com.shraddha.grievance.exception.ResourceNotFoundException;
import com.shraddha.grievance.repository.AreaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor

public class AreaService {
    private  final AreaRepository areaRepository;
    public AreaResponse create (AreaRequest request){
        Area area =new Area();
        area.setName(request.name());
        area.setPincode(request.pincode());
        Area saved=areaRepository.save(area);
        return toResponse(saved);
    }
    public List<AreaResponse>getAll(){
        List<Area> areas=areaRepository.findAll();
        List<AreaResponse>responses=new ArrayList<>();
        for(Area area:areas) {
            responses.add(toResponse(area));
        }
        return responses;
    }
    public AreaResponse getById(Long id){
        Area area=areaRepository.findById(id)
                .orElseThrow(() ->new ResourceNotFoundException("Area not found with id:"+id));
    return toResponse(area);
    }
    public AreaResponse update(Long id, AreaRequest request) {
        Area area = areaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Area not found with id: " + id));
        area.setName(request.name());
        area.setPincode(request.pincode());
        Area saved = areaRepository.save(area);
        return toResponse(saved);
    }
    public void delete(Long id) {
        if (!areaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Area not found with id: " + id);
        }
        areaRepository.deleteById(id);
    }
    private AreaResponse toResponse(Area area) {
        return new AreaResponse(area.getId(), area.getName(), area.getPincode());
    }
}
