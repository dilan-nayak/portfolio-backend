package com.portfolio.config;

import com.portfolio.portfolio.dto.PersonalDetailsDto;
import com.portfolio.auth.entity.AdminUser;
import com.portfolio.portfolio.entity.PortfolioProfile;
import com.portfolio.auth.repository.AdminUserRepository;
import com.portfolio.portfolio.config.DefaultPortfolioFactory;
import com.portfolio.portfolio.repository.PortfolioProfileRepository;
import com.portfolio.portfolio.service.PortfolioMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds required data on first startup.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final PortfolioProfileRepository profileRepository;
    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final DefaultPortfolioFactory defaultPortfolioFactory;
    private final PortfolioMapper portfolioMapper;

    @Value("${portfolio.admin.default-username}")
    private String defaultUsername;

    @Value("${portfolio.admin.default-password}")
    private String defaultPassword;

    @Override
    public void run(String... args) {
        seedProfile();
        seedAdmin();
    }

    private void seedProfile() {
        if (profileRepository.count() > 0) {
            return;
        }

        PersonalDetailsDto defaults = defaultPortfolioFactory.createDefault();
        PortfolioProfile profile = new PortfolioProfile();
        portfolioMapper.updateEntity(defaults, profile);
        profileRepository.save(profile);
        log.info("Seeded default portfolio profile.");
    }

    private void seedAdmin() {
        if (adminUserRepository.findByUsername(defaultUsername).isPresent()) {
            return;
        }

        AdminUser adminUser = new AdminUser();
        adminUser.setUsername(defaultUsername);
        adminUser.setPasswordHash(passwordEncoder.encode(defaultPassword));
        adminUser.setRole("ADMIN");
        adminUser.setActive(true);
        adminUser.setTwoFactorEnabled(false);
        adminUserRepository.save(adminUser);

        log.info("Seeded default admin user '{}'. Change default password immediately.", defaultUsername);
    }
}
