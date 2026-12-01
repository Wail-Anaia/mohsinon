package com.mohsinon.modules.volunteers.web;

import com.mohsinon.core.security.CurrentUserProvider;
import com.mohsinon.modules.volunteers.dto.AddVolunteerSkillRequest;
import com.mohsinon.modules.volunteers.dto.UpdateVolunteerProfileRequest;
import com.mohsinon.modules.volunteers.dto.UpdateVolunteerSkillRequest;
import com.mohsinon.modules.volunteers.dto.VolunteerProfileResponse;
import com.mohsinon.modules.volunteers.dto.VolunteerSkillResponse;
import com.mohsinon.modules.volunteers.service.VolunteerProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/volunteers/me")
@Tag(name = "Volunteer Profiles", description = "Endpoints for managing volunteer profiles and personal skill endorsements")
public class VolunteerProfileController {

    private final VolunteerProfileService volunteerProfileService;
    private final CurrentUserProvider currentUserProvider;

    public VolunteerProfileController(VolunteerProfileService volunteerProfileService,
                                      CurrentUserProvider currentUserProvider) {
        this.volunteerProfileService = volunteerProfileService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    @Operation(
            summary = "Get current user volunteer profile",
            description = "Retrieves the volunteer profile and endorsed skills for the authenticated user.",
            security = @SecurityRequirement(name = "BearerAuth")
    )
    public ResponseEntity<VolunteerProfileResponse> getMyProfile() {
        UUID currentUserId = currentUserProvider.requireCurrentUserId();
        VolunteerProfileResponse response = volunteerProfileService.getMyProfile(currentUserId);
        return ResponseEntity.ok(response);
    }

    @PutMapping
    @Operation(
            summary = "Create or update current user volunteer profile",
            description = "Creates a volunteer profile if absent or updates bio, availability, travel radius, and location for the authenticated user.",
            security = @SecurityRequirement(name = "BearerAuth")
    )
    public ResponseEntity<VolunteerProfileResponse> updateMyProfile(@Valid @RequestBody UpdateVolunteerProfileRequest request) {
        UUID currentUserId = currentUserProvider.requireCurrentUserId();
        VolunteerProfileResponse response = volunteerProfileService.updateMyProfile(currentUserId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/skills")
    @Operation(
            summary = "Get current user endorsed skills",
            description = "Retrieves all endorsed skills for the authenticated user's volunteer profile.",
            security = @SecurityRequirement(name = "BearerAuth")
    )
    public ResponseEntity<List<VolunteerSkillResponse>> getMySkills() {
        UUID currentUserId = currentUserProvider.requireCurrentUserId();
        List<VolunteerSkillResponse> responses = volunteerProfileService.getMySkills(currentUserId);
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/skills")
    @Operation(
            summary = "Add an endorsed skill",
            description = "Associates an active standard skill with proficiency and mentoring flag to the authenticated user's volunteer profile.",
            security = @SecurityRequirement(name = "BearerAuth")
    )
    public ResponseEntity<VolunteerSkillResponse> addSkill(@Valid @RequestBody AddVolunteerSkillRequest request) {
        UUID currentUserId = currentUserProvider.requireCurrentUserId();
        VolunteerSkillResponse response = volunteerProfileService.addSkill(currentUserId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/skills/{skillId}")
    @Operation(
            summary = "Update an endorsed skill",
            description = "Updates proficiency level or mentoring capability for an endorsed skill on the authenticated user's volunteer profile.",
            security = @SecurityRequirement(name = "BearerAuth")
    )
    public ResponseEntity<VolunteerSkillResponse> updateSkill(@PathVariable("skillId") UUID skillId,
                                                              @Valid @RequestBody UpdateVolunteerSkillRequest request) {
        UUID currentUserId = currentUserProvider.requireCurrentUserId();
        VolunteerSkillResponse response = volunteerProfileService.updateSkill(currentUserId, skillId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/skills/{skillId}")
    @Operation(
            summary = "Remove an endorsed skill",
            description = "Removes a skill endorsement from the authenticated user's volunteer profile without deleting the shared skill taxonomy.",
            security = @SecurityRequirement(name = "BearerAuth")
    )
    public ResponseEntity<Void> removeSkill(@PathVariable("skillId") UUID skillId) {
        UUID currentUserId = currentUserProvider.requireCurrentUserId();
        volunteerProfileService.removeSkill(currentUserId, skillId);
        return ResponseEntity.noContent().build();
    }
}
