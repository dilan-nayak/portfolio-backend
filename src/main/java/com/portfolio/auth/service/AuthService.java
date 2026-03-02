package com.portfolio.auth.service;

import com.portfolio.auth.dto.LoginRequest;
import com.portfolio.auth.dto.LoginResponse;
import com.portfolio.auth.dto.MeResponse;
import com.portfolio.auth.security.AdminUserPrincipal;
import com.portfolio.auth.security.JwtService;
import com.portfolio.auth.security.TotpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final TotpService totpService;

    public LoginResponse login(@Valid LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        AdminUserPrincipal principal = (AdminUserPrincipal) authentication.getPrincipal();
        if (Boolean.TRUE.equals(principal.getAdminUser().getTwoFactorEnabled())) {
            if (request.getOtp() == null || request.getOtp().isBlank()) {
                throw new BadCredentialsException("Two-factor code is required.");
            }
            if (!totpService.verifyCode(principal.getAdminUser().getTwoFactorSecret(), request.getOtp())) {
                throw new BadCredentialsException("Invalid two-factor code.");
            }
        }
        String token = jwtService.generateToken(principal);
        return new LoginResponse(token, "Bearer", principal.getUsername());
    }

    public MeResponse me(Authentication authentication) {
        AdminUserPrincipal principal = (AdminUserPrincipal) authentication.getPrincipal();
        return new MeResponse(principal.getUsername(), principal.getAdminUser().getRole());
    }
}
