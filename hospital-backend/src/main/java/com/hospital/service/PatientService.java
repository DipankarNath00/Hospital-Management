package com.hospital.service;

import com.hospital.dto.patient.PatientRequest;
import com.hospital.dto.patient.PatientResponse;
import com.hospital.entity.Patient;
import com.hospital.exception.BusinessRuleException;
import com.hospital.exception.DuplicateResourceException;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;

    @Transactional(readOnly = true)
    public List<PatientResponse> findAll() {
        return patientRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PatientResponse findById(Long id) {
        return patientRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id " + id));
    }

    @Transactional
    public PatientResponse create(PatientRequest request) {
        String email = normalizeEmail(request.getEmail());
        if (email != null && patientRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Patient email already exists");
        }
        Patient patient = buildPatient(request, email);
        return toResponse(patientRepository.save(patient));
    }

    @Transactional
    public PatientResponse update(Long id, PatientRequest request) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id " + id));
        String email = normalizeEmail(request.getEmail());
        if (email != null) {
            patientRepository.findByEmailIgnoreCase(email).ifPresent(other -> {
                if (!other.getId().equals(id)) {
                    throw new DuplicateResourceException("Patient email already exists");
                }
            });
        }
        patient.setFirstName(request.getFirstName().trim());
        patient.setLastName(request.getLastName().trim());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setGender(request.getGender());
        patient.setPhone(trimToNull(request.getPhone()));
        patient.setEmail(email);
        patient.setAddress(trimToNull(request.getAddress()));
        return toResponse(patient);
    }

    @Transactional
    public void delete(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id " + id));
        if (appointmentRepository.countByPatient_Id(id) > 0) {
            throw new BusinessRuleException("Cannot delete patient with existing appointments");
        }
        patientRepository.delete(patient);
    }

    private Patient buildPatient(PatientRequest request, String email) {
        return Patient.builder()
                .firstName(request.getFirstName().trim())
                .lastName(request.getLastName().trim())
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())
                .phone(trimToNull(request.getPhone()))
                .email(email)
                .address(trimToNull(request.getAddress()))
                .build();
    }

    private PatientResponse toResponse(Patient p) {
        return PatientResponse.builder()
                .id(p.getId())
                .firstName(p.getFirstName())
                .lastName(p.getLastName())
                .dateOfBirth(p.getDateOfBirth())
                .gender(p.getGender())
                .phone(p.getPhone())
                .email(p.getEmail())
                .address(p.getAddress())
                .build();
    }

    private static String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return email.trim().toLowerCase();
    }

    private static String trimToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
