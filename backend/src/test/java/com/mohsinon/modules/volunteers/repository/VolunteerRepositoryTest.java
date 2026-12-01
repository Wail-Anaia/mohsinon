package com.mohsinon.modules.volunteers.repository;

import com.mohsinon.core.domain.GeoLocation;
import com.mohsinon.modules.volunteers.domain.ApplicationStatus;
import com.mohsinon.modules.volunteers.domain.AvailabilityType;
import com.mohsinon.modules.volunteers.domain.OpportunityStatus;
import com.mohsinon.modules.volunteers.domain.Skill;
import com.mohsinon.modules.volunteers.domain.SkillCategory;
import com.mohsinon.modules.volunteers.domain.SkillProficiency;
import com.mohsinon.modules.volunteers.domain.VolunteerApplication;
import com.mohsinon.modules.volunteers.domain.VolunteerOpportunity;
import com.mohsinon.modules.volunteers.domain.VolunteerProfile;
import com.mohsinon.modules.volunteers.domain.VolunteerSkill;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
class VolunteerRepositoryTest {

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private VolunteerProfileRepository volunteerProfileRepository;

    @Autowired
    private VolunteerSkillRepository volunteerSkillRepository;

    @Autowired
    private VolunteerOpportunityRepository volunteerOpportunityRepository;

    @Autowired
    private VolunteerApplicationRepository volunteerApplicationRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    @DisplayName("Should persist and find skills by category and name")
    void shouldPersistAndFindSkills() {
        Skill skill = new Skill("Graphic Design Pro", SkillCategory.IT_DIGITAL, "Posters and media");
        skillRepository.save(skill);

        Optional<Skill> found = skillRepository.findByNameIgnoreCase("graphic design pro");
        assertThat(found).isPresent();
        assertThat(found.get().getCategory()).isEqualTo(SkillCategory.IT_DIGITAL);

        List<Skill> digitalSkills = skillRepository.findByCategory(SkillCategory.IT_DIGITAL);
        assertThat(digitalSkills).extracting(Skill::getName).contains("Graphic Design Pro");

        boolean exists = skillRepository.existsByNameIgnoreCase("GRAPHIC DESIGN PRO");
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Should persist and find volunteer profile with embedded GeoLocation")
    void shouldPersistVolunteerProfileWithLocation() {
        UUID userId = UUID.randomUUID();
        VolunteerProfile profile = new VolunteerProfile(userId, AvailabilityType.WEEKDAYS);
        profile.setBio("Community organizer");
        profile.setLocation(GeoLocation.of(48.8566, 2.3522, "Paris", "FR"));

        VolunteerProfile saved = volunteerProfileRepository.save(profile);
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getTravelRadiusKm()).isEqualTo(10);

        Optional<VolunteerProfile> found = volunteerProfileRepository.findByUserId(userId);
        assertThat(found).isPresent();
        assertThat(found.get().getBio()).isEqualTo("Community organizer");
        assertThat(found.get().getLocation().getCity()).isEqualTo("Paris");

        Page<VolunteerProfile> parisProfiles = volunteerProfileRepository.findByLocationCityIgnoreCase(
                "paris", PageRequest.of(0, 10));
        assertThat(parisProfiles.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("Should enforce uniqueness constraint on volunteer profile userId")
    void shouldEnforceUniqueProfileUserId() {
        UUID userId = UUID.randomUUID();
        VolunteerProfile p1 = new VolunteerProfile(userId, AvailabilityType.WEEKENDS);
        volunteerProfileRepository.save(p1);
        entityManager.flush();

        VolunteerProfile p2 = new VolunteerProfile(userId, AvailabilityType.FLEXIBLE);
        volunteerProfileRepository.save(p2);

        assertThatThrownBy(() -> entityManager.flush())
                .isInstanceOfAny(DataIntegrityViolationException.class, ConstraintViolationException.class);
    }

    @Test
    @DisplayName("Should persist VolunteerSkill association with decoupled canMentor flag")
    void shouldPersistVolunteerSkillAssociation() {
        UUID userId = UUID.randomUUID();
        VolunteerProfile profile = volunteerProfileRepository.save(new VolunteerProfile(userId, AvailabilityType.FLEXIBLE));
        Skill skill = skillRepository.save(new Skill("Electrical Work", SkillCategory.DIY_CRAFTS, "Wiring"));

        VolunteerSkill vs = new VolunteerSkill(profile, skill, SkillProficiency.EXPERT, true);
        volunteerSkillRepository.save(vs);
        entityManager.flush();

        Optional<VolunteerSkill> found = volunteerSkillRepository.findByProfileIdAndSkillId(profile.getId(), skill.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getProficiency()).isEqualTo(SkillProficiency.EXPERT);
        assertThat(found.get().isCanMentor()).isTrue();

        List<VolunteerSkill> byProfile = volunteerSkillRepository.findByProfileId(profile.getId());
        assertThat(byProfile).hasSize(1);
    }

    @Test
    @DisplayName("Should enforce unique constraint on (volunteer_profile_id, skill_id)")
    void shouldEnforceUniqueProfileSkillAssociation() {
        UUID userId = UUID.randomUUID();
        VolunteerProfile profile = volunteerProfileRepository.save(new VolunteerProfile(userId, AvailabilityType.FLEXIBLE));
        Skill skill = skillRepository.save(new Skill("Carpentry Fixes", SkillCategory.DIY_CRAFTS, "Furniture"));

        VolunteerSkill vs1 = new VolunteerSkill(profile, skill, SkillProficiency.BEGINNER, false);
        volunteerSkillRepository.save(vs1);
        entityManager.flush();

        VolunteerSkill vs2 = new VolunteerSkill(profile, skill, SkillProficiency.ADVANCED, true);
        volunteerSkillRepository.save(vs2);

        assertThatThrownBy(() -> entityManager.flush())
                .isInstanceOfAny(DataIntegrityViolationException.class, ConstraintViolationException.class);
    }

    @Test
    @DisplayName("Should persist VolunteerOpportunity with capacity, location and required skill")
    void shouldPersistVolunteerOpportunity() {
        UUID organizerId = UUID.randomUUID();
        UUID mosqueId = UUID.randomUUID();
        Skill skill = skillRepository.save(new Skill("Cooking Meals", SkillCategory.FOOD_CATERING, "Kitchen"));

        VolunteerOpportunity opp = new VolunteerOpportunity("Ramadan Meal Packing", organizerId, 15);
        opp.setDescription("Packing food packages for needy families");
        opp.setMosqueId(mosqueId);
        opp.setStatus(OpportunityStatus.OPEN);
        opp.setRequiredSkill(skill);
        opp.setLocation(GeoLocation.of(48.8566, 2.3522, "Paris", "FR"));

        VolunteerOpportunity saved = volunteerOpportunityRepository.save(opp);
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCapacity()).isEqualTo(15);
        assertThat(saved.getEnrolledCount()).isEqualTo(0);

        Page<VolunteerOpportunity> openOpps = volunteerOpportunityRepository.findByStatus(
                OpportunityStatus.OPEN, PageRequest.of(0, 10));
        assertThat(openOpps.getContent()).hasSize(1);

        Page<VolunteerOpportunity> byMosque = volunteerOpportunityRepository.findByMosqueId(
                mosqueId, PageRequest.of(0, 10));
        assertThat(byMosque.getContent()).hasSize(1);

        Page<VolunteerOpportunity> bySkill = volunteerOpportunityRepository.findByRequiredSkillId(
                skill.getId(), PageRequest.of(0, 10));
        assertThat(bySkill.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("Should persist VolunteerApplication and query by opportunity and volunteer")
    void shouldPersistVolunteerApplication() {
        UUID organizerId = UUID.randomUUID();
        VolunteerOpportunity opp = volunteerOpportunityRepository.save(
                new VolunteerOpportunity("Event Setup", organizerId, 5));
        VolunteerProfile profile = volunteerProfileRepository.save(
                new VolunteerProfile(UUID.randomUUID(), AvailabilityType.WEEKENDS));

        VolunteerApplication app = new VolunteerApplication(opp, profile);
        app.setNotes("Ready to help with logistics");
        volunteerApplicationRepository.save(app);
        entityManager.flush();

        Optional<VolunteerApplication> found = volunteerApplicationRepository.findByOpportunityIdAndVolunteerId(
                opp.getId(), profile.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getStatus()).isEqualTo(ApplicationStatus.APPLIED);
        assertThat(found.get().getNotes()).isEqualTo("Ready to help with logistics");

        long appliedCount = volunteerApplicationRepository.countByOpportunityIdAndStatus(
                opp.getId(), ApplicationStatus.APPLIED);
        assertThat(appliedCount).isEqualTo(1);
    }

    @Test
    @DisplayName("Should enforce unique constraint on (opportunity_id, volunteer_id)")
    void shouldEnforceUniqueApplicationPerVolunteerAndOpportunity() {
        UUID organizerId = UUID.randomUUID();
        VolunteerOpportunity opp = volunteerOpportunityRepository.save(
                new VolunteerOpportunity("Event Setup Duplicate", organizerId, 5));
        VolunteerProfile profile = volunteerProfileRepository.save(
                new VolunteerProfile(UUID.randomUUID(), AvailabilityType.WEEKENDS));

        VolunteerApplication app1 = new VolunteerApplication(opp, profile);
        volunteerApplicationRepository.save(app1);
        entityManager.flush();

        VolunteerApplication app2 = new VolunteerApplication(opp, profile);
        volunteerApplicationRepository.save(app2);

        assertThatThrownBy(() -> entityManager.flush())
                .isInstanceOfAny(DataIntegrityViolationException.class, ConstraintViolationException.class);
    }
}
