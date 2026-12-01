package com.mohsinon.modules.volunteers.dto;

import com.mohsinon.modules.volunteers.domain.Skill;
import com.mohsinon.modules.volunteers.domain.SkillCategory;
import com.mohsinon.modules.volunteers.domain.SkillProficiency;
import com.mohsinon.modules.volunteers.domain.VolunteerSkill;

import java.time.Instant;
import java.util.UUID;

public class VolunteerSkillResponse {

    private UUID id;
    private UUID skillId;
    private String skillName;
    private SkillCategory skillCategory;
    private String skillDescription;
    private SkillProficiency proficiency;
    private boolean canMentor;
    private Instant createdAt;

    public VolunteerSkillResponse() {
    }

    public VolunteerSkillResponse(UUID id, UUID skillId, String skillName, SkillCategory skillCategory,
                                  String skillDescription, SkillProficiency proficiency, boolean canMentor, Instant createdAt) {
        this.id = id;
        this.skillId = skillId;
        this.skillName = skillName;
        this.skillCategory = skillCategory;
        this.skillDescription = skillDescription;
        this.proficiency = proficiency;
        this.canMentor = canMentor;
        this.createdAt = createdAt;
    }

    public static VolunteerSkillResponse from(VolunteerSkill volunteerSkill) {
        if (volunteerSkill == null) {
            return null;
        }
        Skill skill = volunteerSkill.getSkill();
        return new VolunteerSkillResponse(
                volunteerSkill.getId(),
                skill != null ? skill.getId() : null,
                skill != null ? skill.getName() : null,
                skill != null ? skill.getCategory() : null,
                skill != null ? skill.getDescription() : null,
                volunteerSkill.getProficiency(),
                volunteerSkill.isCanMentor(),
                volunteerSkill.getCreatedAt()
        );
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getSkillId() {
        return skillId;
    }

    public void setSkillId(UUID skillId) {
        this.skillId = skillId;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public SkillCategory getSkillCategory() {
        return skillCategory;
    }

    public void setSkillCategory(SkillCategory skillCategory) {
        this.skillCategory = skillCategory;
    }

    public String getSkillDescription() {
        return skillDescription;
    }

    public void setSkillDescription(String skillDescription) {
        this.skillDescription = skillDescription;
    }

    public SkillProficiency getProficiency() {
        return proficiency;
    }

    public void setProficiency(SkillProficiency proficiency) {
        this.proficiency = proficiency;
    }

    public boolean isCanMentor() {
        return canMentor;
    }

    public void setCanMentor(boolean canMentor) {
        this.canMentor = canMentor;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
