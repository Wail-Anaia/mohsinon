package com.mohsinon.modules.volunteers.domain;

import com.mohsinon.core.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.util.Objects;

/**
 * Domain entity representing a standardized skill in the Mohsinon skills taxonomy.
 */
@Entity
@Table(
        name = "skills",
        indexes = {
                @Index(name = "idx_skills_category", columnList = "category"),
                @Index(name = "idx_skills_active", columnList = "active")
        }
)
public class Skill extends BaseEntity {

    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_DESCRIPTION_LENGTH = 500;

    @Column(name = "name", nullable = false, unique = true, length = MAX_NAME_LENGTH)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private SkillCategory category;

    @Column(name = "description", length = MAX_DESCRIPTION_LENGTH)
    private String description;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    protected Skill() {
    }

    public Skill(String name, SkillCategory category, String description) {
        setName(name);
        setCategory(category);
        setDescription(description);
        this.active = true;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Skill name must not be blank");
        }
        String trimmed = name.trim();
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Skill name exceeds maximum length of " + MAX_NAME_LENGTH);
        }
        this.name = trimmed;
    }

    public SkillCategory getCategory() {
        return category;
    }

    public void setCategory(SkillCategory category) {
        if (category == null) {
            throw new IllegalArgumentException("Skill category must not be null");
        }
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        if (description != null && description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException("Skill description exceeds maximum length of " + MAX_DESCRIPTION_LENGTH);
        }
        this.description = description;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Skill that)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}
