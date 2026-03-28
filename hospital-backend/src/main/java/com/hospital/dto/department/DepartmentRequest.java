package com.hospital.dto.department;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DepartmentRequest {

    @NotBlank
    @Size(max = 120)
    private String name;

    @Size(max = 200)
    private String location;

    @Size(max = 500)
    private String description;
}
