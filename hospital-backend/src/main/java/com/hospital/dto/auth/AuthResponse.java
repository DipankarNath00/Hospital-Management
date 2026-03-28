package com.hospital.dto.auth;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class AuthResponse {
    String token;
    String tokenType;
    String username;
    String role;
}
