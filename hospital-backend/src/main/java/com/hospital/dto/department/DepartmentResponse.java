package com.hospital.dto.department;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class DepartmentResponse {
    Long id;
    String name;
    String location;
    String description;
}
