package com.hospital.dto.auth;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CurrentUserResponse {
    Long id;
    String username;
    String email;
    String role;
    Long doctorId;
}
