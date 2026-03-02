package com.portfolio.auth.service;

import com.portfolio.auth.dto.TwoFactorSetupResponse;
import com.portfolio.auth.dto.TwoFactorStatusResponse;
import com.portfolio.auth.entity.AdminUser;
import com.portfolio.auth.repository.AdminUserRepository;
import com.portfolio.auth.security.TotpService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class TwoFactorService {

    private final AdminUserRepository adminUserRepository;
    private final TotpService totpService;

    @Transactional
    public TwoFactorSetupResponse setup(Authentication authentication) {
        AdminUser adminUser = loadCurrentAdmin(authentication);
        String secret = totpService.generateSecret();
        adminUser.setTwoFactorSecret(secret);
        adminUser.setTwoFactorEnabled(false);
        adminUser.setTwoFactorVerifiedAt(null);
        adminUserRepository.save(adminUser);
        return new TwoFactorSetupResponse(secret, totpService.buildOtpAuthUri(adminUser.getUsername(), secret));
    }

    @Transactional
    public TwoFactorStatusResponse enable(Authentication authentication, String code) {
        AdminUser adminUser = loadCurrentAdmin(authentication);
        if (adminUser.getTwoFactorSecret() == null || adminUser.getTwoFactorSecret().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "2FA setup is required before enabling.");
        }

        if (!totpService.verifyCode(adminUser.getTwoFactorSecret(), code)) {
            throw new ResponseStatusException(BAD_REQUEST, "Invalid 2FA code.");
        }

        adminUser.setTwoFactorEnabled(true);
        adminUser.setTwoFactorVerifiedAt(LocalDateTime.now());
        adminUserRepository.save(adminUser);
        return new TwoFactorStatusResponse(true, true);
    }

    @Transactional
    public TwoFactorStatusResponse disable(Authentication authentication) {
        AdminUser adminUser = loadCurrentAdmin(authentication);
        adminUser.setTwoFactorEnabled(false);
        adminUser.setTwoFactorSecret(null);
        adminUser.setTwoFactorVerifiedAt(null);
        adminUserRepository.save(adminUser);
        return new TwoFactorStatusResponse(false, false);
    }

    @Transactional(readOnly = true)
    public TwoFactorStatusResponse status(Authentication authentication) {
        AdminUser adminUser = loadCurrentAdmin(authentication);
        boolean configured = adminUser.getTwoFactorSecret() != null && !adminUser.getTwoFactorSecret().isBlank();
        return new TwoFactorStatusResponse(Boolean.TRUE.equals(adminUser.getTwoFactorEnabled()), configured);
    }

    private AdminUser loadCurrentAdmin(Authentication authentication) {
        String username = authentication.getName();
        return adminUserRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Admin user not found."));
    }
}
