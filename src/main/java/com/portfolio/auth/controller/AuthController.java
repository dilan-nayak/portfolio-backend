package com.portfolio.auth.controller;

import com.portfolio.auth.dto.LoginRequest;
import com.portfolio.auth.dto.LoginResponse;
import com.portfolio.auth.dto.MeResponse;
import com.portfolio.auth.dto.TwoFactorSetupResponse;
import com.portfolio.auth.dto.TwoFactorStatusResponse;
import com.portfolio.auth.dto.TwoFactorVerifyRequest;
import com.portfolio.auth.service.AuthService;
import com.portfolio.auth.service.TwoFactorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final TwoFactorService twoFactorService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<MeResponse> me(Authentication authentication) {
        return ResponseEntity.ok(authService.me(authentication));
    }

    @GetMapping("/2fa/status")
    public ResponseEntity<TwoFactorStatusResponse> twoFactorStatus(Authentication authentication) {
        return ResponseEntity.ok(twoFactorService.status(authentication));
    }

    @PostMapping("/2fa/setup")
    public ResponseEntity<TwoFactorSetupResponse> twoFactorSetup(Authentication authentication) {
        return ResponseEntity.ok(twoFactorService.setup(authentication));
    }

    @PostMapping("/2fa/enable")
    public ResponseEntity<TwoFactorStatusResponse> twoFactorEnable(
            Authentication authentication,
            @Valid @RequestBody TwoFactorVerifyRequest request
    ) {
        return ResponseEntity.ok(twoFactorService.enable(authentication, request.getCode()));
    }

    @PostMapping("/2fa/disable")
    public ResponseEntity<TwoFactorStatusResponse> twoFactorDisable(Authentication authentication) {
        return ResponseEntity.ok(twoFactorService.disable(authentication));
    }
}
