package com.portfolio.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank
    private String username;

    @NotBlank
    private String password;

    // Optional for first-factor login, required when account has 2FA enabled.
    private String otp;
}
