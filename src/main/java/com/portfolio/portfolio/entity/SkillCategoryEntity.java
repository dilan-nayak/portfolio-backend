package com.portfolio.portfolio.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "skill_categories")
public class SkillCategoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int sortOrder;

    @Column(nullable = false, length = 120)
    private String category;

    @Column(nullable = false, length = 50)
    private String color;

    @ElementCollection
    @CollectionTable(name = "skill_category_techs", joinColumns = @JoinColumn(name = "category_id"))
    @OrderColumn(name = "tech_order")
    @Column(name = "tech_name", nullable = false, length = 150)
    private List<String> techs = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_id", nullable = false)
    private PortfolioProfile profile;
}
