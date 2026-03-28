package com.hospital.dto.patient;

import com.hospital.entity.Patient;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;

@Value
@Builder
public class PatientResponse {
    Long id;
    String firstName;
    String lastName;
    LocalDate dateOfBirth;
    Patient.Gender gender;
    String phone;
    String email;
    String address;
}
