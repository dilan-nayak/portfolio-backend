package com.portfolio.portfolio.controller;

import com.portfolio.portfolio.dto.PersonalDetailsDto;
import com.portfolio.portfolio.service.PortfolioProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public read-only API consumed by portfolio pages.
 */
@RestController
@RequestMapping("/api/portfolio")
@RequiredArgsConstructor
public class PortfolioPublicController {

    private final PortfolioProfileService profileService;

    @GetMapping
    public ResponseEntity<PersonalDetailsDto> getProfile() {
        return ResponseEntity.ok(profileService.getPublicProfile());
    }
}
