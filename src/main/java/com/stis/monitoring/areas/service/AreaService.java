package com.stis.monitoring.areas.service;

import com.stis.monitoring.areas.dto.AreaDto;
import com.stis.monitoring.areas.dto.CreateAreaRequest;
import com.stis.monitoring.areas.entity.Area;
import com.stis.monitoring.areas.repository.AreaRepository;
import com.stis.monitoring.common.dto.PageResponse;
import com.stis.monitoring.common.enums.AreaLevel;
import com.stis.monitoring.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AreaService {

    private final AreaRepository areaRepository;

    public PageResponse<AreaDto> getAllAreas(AreaLevel level, String parentCode, String q, int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Area> areaPage = areaRepository.findByFilters(level, parentCode, q, pageable);

        return new PageResponse<>(
                areaPage.getContent().stream().map(this::mapToDto).toList(),
                areaPage.getNumber(),
                areaPage.getSize(),
                areaPage.getTotalElements(),
                areaPage.getTotalPages(),
                areaPage.isLast()
        );
    }

    public AreaDto getAreaById(Long id) {
        Area area = areaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Area not found with id: " + id));
        return mapToDto(area);
    }

    @Transactional
    public AreaDto createArea(CreateAreaRequest request) {
        if (areaRepository.existsByCode(request.getCode())) {
            throw new IllegalArgumentException("Area code already exists: " + request.getCode());
        }

        Area area = new Area();
        area.setCode(request.getCode());
        area.setName(request.getName());
        area.setParentCode(request.getParentCode());
        area.setLevel(request.getLevel());

        return mapToDto(areaRepository.save(area));
    }

    @Transactional
    public AreaDto updateArea(Long id, CreateAreaRequest request) {
        Area area = areaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Area not found with id: " + id));

        // Check if code is being changed and already exists
        if (!area.getCode().equals(request.getCode()) && areaRepository.existsByCode(request.getCode())) {
            throw new IllegalArgumentException("Area code already exists: " + request.getCode());
        }

        area.setCode(request.getCode());
        area.setName(request.getName());
        area.setParentCode(request.getParentCode());
        area.setLevel(request.getLevel());

        return mapToDto(areaRepository.save(area));
    }

    @Transactional
    public void deleteArea(Long id) {
        if (!areaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Area not found with id: " + id);
        }
        areaRepository.deleteById(id);
    }

    private AreaDto mapToDto(Area area) {
        return new AreaDto(
                area.getId(),
                area.getCode(),
                area.getName(),
                area.getParentCode(),
                area.getLevel()
        );
    }
}
