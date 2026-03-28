package com.hospital.dto.doctor;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class DoctorResponse {
    Long id;
    Long departmentId;
    String departmentName;
    String firstName;
    String lastName;
    String specialization;
    String email;
    String phone;
}
