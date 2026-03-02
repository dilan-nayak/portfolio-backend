package com.portfolio.auth.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Admin-only account used for login and write operations.
 */
@Getter
@Setter
@Entity
@Table(name = "admin_users")
public class AdminUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String username;

    @Column(nullable = false, length = 255)
    private String passwordHash;

    @Column(nullable = false, length = 50)
    private String role = "ADMIN";

    @Column(nullable = false)
    private boolean active = true;

    @Column
    private Boolean twoFactorEnabled = false;

    @Column(length = 128)
    private String twoFactorSecret;

    @Column
    private LocalDateTime twoFactorVerifiedAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
