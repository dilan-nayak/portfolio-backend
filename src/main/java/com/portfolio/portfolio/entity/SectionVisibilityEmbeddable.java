package com.portfolio.portfolio.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

/**
 * Embeddable block used to enable/disable sections from admin.
 */
@Getter
@Setter
@Embeddable
public class SectionVisibilityEmbeddable {

    @Column(name = "section_home")
    private Boolean home = true;

    @Column(name = "section_about", nullable = false)
    private boolean about = true;

    @Column(name = "section_skills", nullable = false)
    private boolean skills = true;

    @Column(name = "section_experience", nullable = false)
    private boolean experience = true;

    @Column(name = "section_projects", nullable = false)
    private boolean projects = true;

    @Column(name = "section_study")
    private Boolean study = true;

    @Column(name = "section_blog")
    private Boolean blog = false;

    @Column(name = "section_contact", nullable = false)
    private boolean contact = true;
}
