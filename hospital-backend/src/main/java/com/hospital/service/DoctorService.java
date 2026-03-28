package com.hospital.service;

import com.hospital.dto.doctor.DoctorRequest;
import com.hospital.dto.doctor.DoctorResponse;
import com.hospital.entity.Department;
import com.hospital.entity.Doctor;
import com.hospital.exception.BusinessRuleException;
import com.hospital.exception.DuplicateResourceException;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.AppUserRepository;
import com.hospital.repository.DepartmentRepository;
import com.hospital.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final AppointmentRepository appointmentRepository;
    private final AppUserRepository appUserRepository;

    @Transactional(readOnly = true)
    public List<DoctorResponse> findAll() {
        return doctorRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DoctorResponse findById(Long id) {
        return doctorRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id " + id));
    }

    @Transactional
    public DoctorResponse create(DoctorRequest request) {
        if (doctorRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new DuplicateResourceException("Doctor email already exists");
        }
        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id " + request.getDepartmentId()));
        Doctor doctor = Doctor.builder()
                .department(department)
                .firstName(request.getFirstName().trim())
                .lastName(request.getLastName().trim())
                .specialization(request.getSpecialization().trim())
                .email(request.getEmail().trim().toLowerCase())
                .phone(trimToNull(request.getPhone()))
                .build();
        return toResponse(doctorRepository.save(doctor));
    }

    @Transactional
    public DoctorResponse update(Long id, DoctorRequest request) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id " + id));
        if (!doctor.getEmail().equalsIgnoreCase(request.getEmail())
                && doctorRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new DuplicateResourceException("Doctor email already exists");
        }
        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id " + request.getDepartmentId()));
        doctor.setDepartment(department);
        doctor.setFirstName(request.getFirstName().trim());
        doctor.setLastName(request.getLastName().trim());
        doctor.setSpecialization(request.getSpecialization().trim());
        doctor.setEmail(request.getEmail().trim().toLowerCase());
        doctor.setPhone(trimToNull(request.getPhone()));
        return toResponse(doctor);
    }

    @Transactional
    public void delete(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id " + id));
        if (appointmentRepository.countByDoctor_Id(id) > 0) {
            throw new BusinessRuleException("Cannot delete doctor with existing appointments");
        }
        if (appUserRepository.existsByDoctor_Id(id)) {
            throw new BusinessRuleException("Cannot delete doctor linked to a user account");
        }
        doctorRepository.delete(doctor);
    }

    private DoctorResponse toResponse(Doctor d) {
        return DoctorResponse.builder()
                .id(d.getId())
                .departmentId(d.getDepartment().getId())
                .departmentName(d.getDepartment().getName())
                .firstName(d.getFirstName())
                .lastName(d.getLastName())
                .specialization(d.getSpecialization())
                .email(d.getEmail())
                .phone(d.getPhone())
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
