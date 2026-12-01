package com.mohsinon.modules.volunteers.service;

import com.mohsinon.core.domain.GeoLocation;
import com.mohsinon.core.exception.ConflictException;
import com.mohsinon.core.exception.ResourceNotFoundException;
import com.mohsinon.core.exception.ValidationException;
import com.mohsinon.modules.volunteers.domain.AvailabilityType;
import com.mohsinon.modules.volunteers.domain.Skill;
import com.mohsinon.modules.volunteers.domain.SkillProficiency;
import com.mohsinon.modules.volunteers.domain.VolunteerProfile;
import com.mohsinon.modules.volunteers.domain.VolunteerSkill;
import com.mohsinon.modules.volunteers.dto.AddVolunteerSkillRequest;
import com.mohsinon.modules.volunteers.dto.UpdateVolunteerProfileRequest;
import com.mohsinon.modules.volunteers.dto.UpdateVolunteerSkillRequest;
import com.mohsinon.modules.volunteers.dto.VolunteerProfileResponse;
import com.mohsinon.modules.volunteers.dto.VolunteerSkillResponse;
import com.mohsinon.modules.volunteers.repository.SkillRepository;
import com.mohsinon.modules.volunteers.repository.VolunteerProfileRepository;
import com.mohsinon.modules.volunteers.repository.VolunteerSkillRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class DefaultVolunteerProfileService implements VolunteerProfileService {

    private static final Logger log = LoggerFactory.getLogger(DefaultVolunteerProfileService.class);

    private final VolunteerProfileRepository volunteerProfileRepository;
    private final SkillRepository skillRepository;
    private final VolunteerSkillRepository volunteerSkillRepository;

    public DefaultVolunteerProfileService(VolunteerProfileRepository volunteerProfileRepository,
                                          SkillRepository skillRepository,
                                          VolunteerSkillRepository volunteerSkillRepository) {
        this.volunteerProfileRepository = volunteerProfileRepository;
        this.skillRepository = skillRepository;
        this.volunteerSkillRepository = volunteerSkillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public VolunteerProfileResponse getMyProfile(UUID userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID must not be null.");
        }

        VolunteerProfile profile = volunteerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("VolunteerProfile", "userId", userId.toString()));

        return VolunteerProfileResponse.from(profile);
    }

    @Override
    public VolunteerProfileResponse updateMyProfile(UUID userId, UpdateVolunteerProfileRequest request) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID must not be null.");
        }
        if (request == null) {
            throw new IllegalArgumentException("Request must not be null.");
        }

        VolunteerProfile profile = volunteerProfileRepository.findByUserId(userId)
                .orElseGet(() -> {
                    log.info("Creating new volunteer profile for user '{}'", userId);
                    AvailabilityType availability = request.getAvailability() != null
                            ? request.getAvailability()
                            : AvailabilityType.FLEXIBLE;
                    return new VolunteerProfile(userId, availability);
                });

        if (request.getBio() != null) {
            profile.setBio(request.getBio());
        }
        if (request.getAvailability() != null) {
            profile.setAvailability(request.getAvailability());
        }
        if (request.getTravelRadiusKm() != null) {
            profile.setTravelRadiusKm(request.getTravelRadiusKm());
        }

        if (request.getCity() != null || request.getCountryCode() != null
                || request.getLatitude() != null || request.getLongitude() != null) {
            profile.setLocation(GeoLocation.of(
                    request.getLatitude(),
                    request.getLongitude(),
                    request.getCity(),
                    request.getCountryCode()
            ));
        }

        VolunteerProfile saved = volunteerProfileRepository.save(profile);
        log.info("Volunteer profile updated for user '{}'", userId);
        return VolunteerProfileResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VolunteerSkillResponse> getMySkills(UUID userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID must not be null.");
        }

        VolunteerProfile profile = volunteerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("VolunteerProfile", "userId", userId.toString()));

        List<VolunteerSkill> skills = volunteerSkillRepository.findByProfileId(profile.getId());
        return skills.stream()
                .map(VolunteerSkillResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    public VolunteerSkillResponse addSkill(UUID userId, AddVolunteerSkillRequest request) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID must not be null.");
        }
        if (request == null || request.getSkillId() == null) {
            throw new IllegalArgumentException("Skill request and skill ID must not be null.");
        }

        VolunteerProfile profile = volunteerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("VolunteerProfile", "userId", userId.toString()));

        Skill skill = skillRepository.findById(request.getSkillId())
                .orElseThrow(() -> new ResourceNotFoundException("Skill", request.getSkillId()));

        if (!skill.isActive()) {
            throw new ValidationException("Skill '" + skill.getName() + "' is inactive and cannot be associated.");
        }

        if (volunteerSkillRepository.existsByProfileIdAndSkillId(profile.getId(), skill.getId())) {
            throw new ConflictException("Skill '" + skill.getName() + "' is already associated with this profile.");
        }

        SkillProficiency proficiency = request.getProficiency() != null
                ? request.getProficiency()
                : SkillProficiency.BEGINNER;

        VolunteerSkill volunteerSkill = new VolunteerSkill(profile, skill, proficiency, request.isCanMentor());
        VolunteerSkill saved = volunteerSkillRepository.save(volunteerSkill);
        log.info("Skill '{}' added to volunteer profile of user '{}'", skill.getName(), userId);

        return VolunteerSkillResponse.from(saved);
    }

    @Override
    public VolunteerSkillResponse updateSkill(UUID userId, UUID skillId, UpdateVolunteerSkillRequest request) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID must not be null.");
        }
        if (skillId == null) {
            throw new IllegalArgumentException("Skill ID must not be null.");
        }
        if (request == null || request.getProficiency() == null) {
            throw new IllegalArgumentException("Proficiency must not be null.");
        }

        VolunteerProfile profile = volunteerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("VolunteerProfile", "userId", userId.toString()));

        VolunteerSkill volunteerSkill = volunteerSkillRepository.findByProfileIdAndSkillId(profile.getId(), skillId)
                .orElseThrow(() -> new ResourceNotFoundException("VolunteerSkill", "skillId", skillId.toString()));

        volunteerSkill.setProficiency(request.getProficiency());
        volunteerSkill.setCanMentor(request.isCanMentor());

        VolunteerSkill saved = volunteerSkillRepository.save(volunteerSkill);
        log.info("Skill '{}' updated for volunteer profile of user '{}'", skillId, userId);

        return VolunteerSkillResponse.from(saved);
    }

    @Override
    public void removeSkill(UUID userId, UUID skillId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID must not be null.");
        }
        if (skillId == null) {
            throw new IllegalArgumentException("Skill ID must not be null.");
        }

        VolunteerProfile profile = volunteerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("VolunteerProfile", "userId", userId.toString()));

        VolunteerSkill volunteerSkill = volunteerSkillRepository.findByProfileIdAndSkillId(profile.getId(), skillId)
                .orElseThrow(() -> new ResourceNotFoundException("VolunteerSkill", "skillId", skillId.toString()));

        profile.removeSkill(volunteerSkill.getSkill());
        volunteerSkillRepository.delete(volunteerSkill);
        log.info("Skill association '{}' removed from volunteer profile of user '{}'", skillId, userId);
    }
}
