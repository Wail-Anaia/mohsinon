package com.mohsinon.modules.volunteers.domain;

import com.mohsinon.core.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.Objects;

/**
 * Join entity representing an individual volunteer's endorsed skill,
 * including their assessed proficiency level and whether they are willing
 * and able to mentor other volunteers in this specific skill.
 */
@Entity
@Table(
        name = "volunteer_skills",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_volunteer_skills_profile_skill", columnNames = {"volunteer_profile_id", "skill_id"})
        },
        indexes = {
                @Index(name = "idx_volunteer_skills_profile_id", columnList = "volunteer_profile_id"),
                @Index(name = "idx_volunteer_skills_skill_id", columnList = "skill_id")
        }
)
public class VolunteerSkill extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "volunteer_profile_id", nullable = false)
    private VolunteerProfile profile;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Enumerated(EnumType.STRING)
    @Column(name = "proficiency", nullable = false, length = 30)
    private SkillProficiency proficiency = SkillProficiency.BEGINNER;

    @Column(name = "can_mentor", nullable = false)
    private boolean canMentor = false;

    protected VolunteerSkill() {
    }

    public VolunteerSkill(VolunteerProfile profile, Skill skill, SkillProficiency proficiency, boolean canMentor) {
        setProfile(profile);
        setSkill(skill);
        setProficiency(proficiency);
        this.canMentor = canMentor;
    }

    public VolunteerProfile getProfile() {
        return profile;
    }

    public void setProfile(VolunteerProfile profile) {
        if (profile == null) {
            throw new IllegalArgumentException("Volunteer profile must not be null");
        }
        this.profile = profile;
    }

    public Skill getSkill() {
        return skill;
    }

    public void setSkill(Skill skill) {
        if (skill == null) {
            throw new IllegalArgumentException("Skill must not be null");
        }
        this.skill = skill;
    }

    public SkillProficiency getProficiency() {
        return proficiency;
    }

    public void setProficiency(SkillProficiency proficiency) {
        if (proficiency == null) {
            throw new IllegalArgumentException("Skill proficiency must not be null");
        }
        this.proficiency = proficiency;
    }

    public boolean isCanMentor() {
        return canMentor;
    }

    public void setCanMentor(boolean canMentor) {
        this.canMentor = canMentor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof VolunteerSkill that)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(profile, that.profile) && Objects.equals(skill, that.skill);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}
