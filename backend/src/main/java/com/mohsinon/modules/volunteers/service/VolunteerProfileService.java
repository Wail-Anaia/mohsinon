package com.mohsinon.modules.volunteers.service;

import com.mohsinon.modules.volunteers.dto.AddVolunteerSkillRequest;
import com.mohsinon.modules.volunteers.dto.UpdateVolunteerProfileRequest;
import com.mohsinon.modules.volunteers.dto.UpdateVolunteerSkillRequest;
import com.mohsinon.modules.volunteers.dto.VolunteerProfileResponse;
import com.mohsinon.modules.volunteers.dto.VolunteerSkillResponse;

import java.util.List;
import java.util.UUID;

public interface VolunteerProfileService {

    VolunteerProfileResponse getMyProfile(UUID userId);

    VolunteerProfileResponse updateMyProfile(UUID userId, UpdateVolunteerProfileRequest request);

    List<VolunteerSkillResponse> getMySkills(UUID userId);

    VolunteerSkillResponse addSkill(UUID userId, AddVolunteerSkillRequest request);

    VolunteerSkillResponse updateSkill(UUID userId, UUID skillId, UpdateVolunteerSkillRequest request);

    void removeSkill(UUID userId, UUID skillId);
}
