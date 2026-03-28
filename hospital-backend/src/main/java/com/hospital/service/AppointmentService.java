package com.hospital.service;

import com.hospital.dto.appointment.AppointmentRequest;
import com.hospital.dto.appointment.AppointmentResponse;
import com.hospital.entity.Appointment;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import com.hospital.exception.BusinessRuleException;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private static final int SLOT_MINUTES = 30;

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    @Transactional(readOnly = true)
    public List<AppointmentResponse> findAll() {
        return appointmentRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AppointmentResponse findById(Long id) {
        return appointmentRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id " + id));
    }

    @Transactional
    public AppointmentResponse create(AppointmentRequest request) {
        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id " + request.getPatientId()));
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id " + request.getDoctorId()));
        assertNoOverlap(doctor.getId(), request.getScheduledAt(), null);
        Appointment appt = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .scheduledAt(request.getScheduledAt())
                .status(request.getStatus())
                .notes(trimToNull(request.getNotes()))
                .build();
        return toResponse(appointmentRepository.save(appt));
    }

    @Transactional
    public AppointmentResponse update(Long id, AppointmentRequest request) {
        Appointment appt = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id " + id));
        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id " + request.getPatientId()));
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id " + request.getDoctorId()));
        assertNoOverlap(doctor.getId(), request.getScheduledAt(), id);
        appt.setPatient(patient);
        appt.setDoctor(doctor);
        appt.setScheduledAt(request.getScheduledAt());
        appt.setStatus(request.getStatus());
        appt.setNotes(trimToNull(request.getNotes()));
        return toResponse(appt);
    }

    @Transactional
    public void delete(Long id) {
        Appointment appt = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id " + id));
        appointmentRepository.delete(appt);
    }

    private void assertNoOverlap(Long doctorId, LocalDateTime start, Long ignoreId) {
        LocalDateTime windowStart = start.minusMinutes(SLOT_MINUTES);
        LocalDateTime windowEnd = start.plusMinutes(SLOT_MINUTES);
        List<Appointment> collisions = appointmentRepository.findByDoctor_IdAndScheduledAtBetween(
                doctorId, windowStart, windowEnd);
        boolean conflict = collisions.stream().anyMatch(a -> ignoreId == null || !a.getId().equals(ignoreId));
        if (conflict) {
            throw new BusinessRuleException("Doctor has another appointment within " + SLOT_MINUTES + " minutes of this time");
        }
    }

    private AppointmentResponse toResponse(Appointment a) {
        return AppointmentResponse.builder()
                .id(a.getId())
                .patientId(a.getPatient().getId())
                .patientName(a.getPatient().getFirstName() + " " + a.getPatient().getLastName())
                .doctorId(a.getDoctor().getId())
                .doctorName(a.getDoctor().getFirstName() + " " + a.getDoctor().getLastName())
                .scheduledAt(a.getScheduledAt())
                .status(a.getStatus())
                .notes(a.getNotes())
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
