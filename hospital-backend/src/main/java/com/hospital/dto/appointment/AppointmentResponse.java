package com.hospital.dto.appointment;

import com.hospital.entity.Appointment;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

@Value
@Builder
public class AppointmentResponse {
    Long id;
    Long patientId;
    String patientName;
    Long doctorId;
    String doctorName;
    LocalDateTime scheduledAt;
    Appointment.AppointmentStatus status;
    String notes;
}
