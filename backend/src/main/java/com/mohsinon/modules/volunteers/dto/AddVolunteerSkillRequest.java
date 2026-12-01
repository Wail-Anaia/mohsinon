package com.mohsinon.modules.volunteers.dto;

import com.mohsinon.modules.volunteers.domain.SkillProficiency;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class AddVolunteerSkillRequest {

    @NotNull(message = "Skill ID is required")
    private UUID skillId;

    @NotNull(message = "Skill proficiency is required")
    private SkillProficiency proficiency = SkillProficiency.BEGINNER;

    private boolean canMentor = false;

    public AddVolunteerSkillRequest() {
    }

    public AddVolunteerSkillRequest(UUID skillId, SkillProficiency proficiency, boolean canMentor) {
        this.skillId = skillId;
        this.proficiency = proficiency != null ? proficiency : SkillProficiency.BEGINNER;
        this.canMentor = canMentor;
    }

    public UUID getSkillId() {
        return skillId;
    }

    public void setSkillId(UUID skillId) {
        this.skillId = skillId;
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
}
