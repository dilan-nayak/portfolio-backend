package com.portfolio.portfolio.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "experience_companies")
public class ExperienceCompanyEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int sortOrder;

    @Column(nullable = false, length = 180)
    private String company;

    @Column(length = 120)
    private String companyDisplayName;

    @Column(length = 500)
    private String companyUrl;

    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<ExperienceRoleEntity> roles = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_id", nullable = false)
    private PortfolioProfile profile;

    public void addRole(ExperienceRoleEntity role) {
        role.setCompany(this);
        this.roles.add(role);
    }
}
