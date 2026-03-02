package com.portfolio.portfolio.repository;

import com.portfolio.portfolio.entity.PortfolioProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PortfolioProfileRepository extends JpaRepository<PortfolioProfile, Long> {
    /**
     * There is exactly one portfolio profile row in this app.
     * Fetching the first row directly avoids loading all rows into memory.
     */
    Optional<PortfolioProfile> findTopByOrderByIdAsc();
}
