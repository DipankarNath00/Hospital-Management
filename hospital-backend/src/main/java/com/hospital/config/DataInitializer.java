package com.hospital.config;

import com.hospital.entity.AppUser;
import com.hospital.entity.Appointment;
import com.hospital.entity.Department;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import com.hospital.repository.AppUserRepository;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DepartmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seed() {
        return args -> {
            if (appUserRepository.count() > 0) {
                return;
            }

            Department cardiology = departmentRepository.save(Department.builder()
                    .name("Cardiology")
                    .location("Building A, Floor 2")
                    .description("Heart and vascular care")
                    .build());
            Department emergency = departmentRepository.save(Department.builder()
                    .name("Emergency")
                    .location("Building A, Ground")
                    .description("24/7 emergency services")
                    .build());

            Doctor drSmith = doctorRepository.save(Doctor.builder()
                    .department(cardiology)
                    .firstName("Alice")
                    .lastName("Smith")
                    .specialization("Interventional Cardiology")
                    .email("alice.smith@hospital.example")
                    .phone("555-0101")
                    .build());
            doctorRepository.save(Doctor.builder()
                    .department(emergency)
                    .firstName("Bob")
                    .lastName("Jones")
                    .specialization("Emergency Medicine")
                    .email("bob.jones@hospital.example")
                    .phone("555-0102")
                    .build());

            Patient samplePatient = patientRepository.save(Patient.builder()
                    .firstName("Jane")
                    .lastName("Doe")
                    .dateOfBirth(LocalDate.of(1990, 5, 20))
                    .gender(Patient.Gender.FEMALE)
                    .phone("555-0201")
                    .email("jane.doe@example.com")
                    .address("123 Main St")
                    .build());

            appointmentRepository.save(Appointment.builder()
                    .patient(samplePatient)
                    .doctor(drSmith)
                    .scheduledAt(LocalDateTime.now().plusDays(1).withHour(10).withMinute(0))
                    .status(Appointment.AppointmentStatus.SCHEDULED)
                    .notes("Follow-up consultation")
                    .build());

            appUserRepository.save(AppUser.builder()
                    .username("admin")
                    .email("admin@hospital.example")
                    .passwordHash(passwordEncoder.encode("Admin123!"))
                    .role(AppUser.Role.ADMIN)
                    .enabled(true)
                    .build());

            appUserRepository.save(AppUser.builder()
                    .username("staff1")
                    .email("staff1@hospital.example")
                    .passwordHash(passwordEncoder.encode("Staff123!"))
                    .role(AppUser.Role.STAFF)
                    .enabled(true)
                    .build());
        };
    }
}
