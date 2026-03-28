package com.hospital.service;

import com.hospital.dto.department.DepartmentRequest;
import com.hospital.dto.department.DepartmentResponse;
import com.hospital.entity.Department;
import com.hospital.exception.BusinessRuleException;
import com.hospital.exception.DuplicateResourceException;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.repository.DepartmentRepository;
import com.hospital.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;

    @Transactional(readOnly = true)
    public List<DepartmentResponse> findAll() {
        return departmentRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponse findById(Long id) {
        return departmentRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id " + id));
    }

    @Transactional
    public DepartmentResponse create(DepartmentRequest request) {
        if (departmentRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("Department with this name already exists");
        }
        Department entity = Department.builder()
                .name(request.getName().trim())
                .location(trimToNull(request.getLocation()))
                .description(trimToNull(request.getDescription()))
                .build();
        return toResponse(departmentRepository.save(entity));
    }

    @Transactional
    public DepartmentResponse update(Long id, DepartmentRequest request) {
        Department entity = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id " + id));
        if (!entity.getName().equalsIgnoreCase(request.getName())
                && departmentRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("Department with this name already exists");
        }
        entity.setName(request.getName().trim());
        entity.setLocation(trimToNull(request.getLocation()));
        entity.setDescription(trimToNull(request.getDescription()));
        return toResponse(entity);
    }

    @Transactional
    public void delete(Long id) {
        Department entity = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id " + id));
        if (doctorRepository.countByDepartment_Id(id) > 0) {
            throw new BusinessRuleException("Cannot delete department that has assigned doctors");
        }
        departmentRepository.delete(entity);
    }

    private DepartmentResponse toResponse(Department d) {
        return DepartmentResponse.builder()
                .id(d.getId())
                .name(d.getName())
                .location(d.getLocation())
                .description(d.getDescription())
                .build();
    }

    private static String trimToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
