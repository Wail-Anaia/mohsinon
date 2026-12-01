package com.mohsinon.modules.volunteers.dto;

import com.mohsinon.modules.volunteers.domain.SkillProficiency;
import jakarta.validation.constraints.NotNull;

public class UpdateVolunteerSkillRequest {

    @NotNull(message = "Skill proficiency is required")
    private SkillProficiency proficiency;

    private boolean canMentor = false;

    public UpdateVolunteerSkillRequest() {
    }

    public UpdateVolunteerSkillRequest(SkillProficiency proficiency, boolean canMentor) {
        this.proficiency = proficiency;
        this.canMentor = canMentor;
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
