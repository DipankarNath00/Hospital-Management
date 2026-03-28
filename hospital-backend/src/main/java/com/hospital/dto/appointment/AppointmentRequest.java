package com.hospital.dto.appointment;

import com.hospital.entity.Appointment;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AppointmentRequest {

    @NotNull
    private Long patientId;

    @NotNull
    private Long doctorId;

    @NotNull
    private LocalDateTime scheduledAt;

    @NotNull
    private Appointment.AppointmentStatus status;

    @Size(max = 1000)
    private String notes;
}
