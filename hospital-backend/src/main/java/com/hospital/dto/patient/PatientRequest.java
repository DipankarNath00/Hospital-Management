package com.hospital.dto.patient;

import com.hospital.entity.Patient;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class PatientRequest {

    @NotBlank
    @Size(max = 80)
    private String firstName;

    @NotBlank
    @Size(max = 80)
    private String lastName;

    @NotNull
    private LocalDate dateOfBirth;

    @NotNull
    private Patient.Gender gender;

    @Size(max = 40)
    private String phone;

    @Email
    @Size(max = 160)
    private String email;

    @Size(max = 500)
    private String address;
}
