package com.mohsinon.modules.volunteers.domain;

import com.mohsinon.core.domain.GeoLocation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VolunteerDomainTest {

    @Nested
    @DisplayName("Skill Domain Tests")
    class SkillTests {

        @Test
        @DisplayName("Should create valid skill with name, category and description")
        void shouldCreateValidSkill() {
            Skill skill = new Skill("Woodworking", SkillCategory.DIY_CRAFTS, "Carpentry and furniture repairs");

            assertThat(skill.getName()).isEqualTo("Woodworking");
            assertThat(skill.getCategory()).isEqualTo(SkillCategory.DIY_CRAFTS);
            assertThat(skill.getDescription()).isEqualTo("Carpentry and furniture repairs");
            assertThat(skill.isActive()).isTrue();
        }

        @Test
        @DisplayName("Should reject blank or null skill name")
        void shouldRejectInvalidName() {
            assertThatThrownBy(() -> new Skill(null, SkillCategory.DIY_CRAFTS, "desc"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Skill name must not be blank");

            assertThatThrownBy(() -> new Skill("   ", SkillCategory.DIY_CRAFTS, "desc"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Skill name must not be blank");
        }

        @Test
        @DisplayName("Should reject skill name exceeding maximum length")
        void shouldRejectNameTooLong() {
            String longName = "A".repeat(Skill.MAX_NAME_LENGTH + 1);
            assertThatThrownBy(() -> new Skill(longName, SkillCategory.DIY_CRAFTS, "desc"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Skill name exceeds maximum length");
        }

        @Test
        @DisplayName("Should reject null skill category")
        void shouldRejectNullCategory() {
            assertThatThrownBy(() -> new Skill("Valid Name", null, "desc"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Skill category must not be null");
        }

        @Test
        @DisplayName("Should reject description exceeding maximum length")
        void shouldRejectDescriptionTooLong() {
            String longDesc = "D".repeat(Skill.MAX_DESCRIPTION_LENGTH + 1);
            assertThatThrownBy(() -> new Skill("Valid Name", SkillCategory.IT_DIGITAL, longDesc))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Skill description exceeds maximum length");
        }
    }

    @Nested
    @DisplayName("SkillProficiency and Mentoring Decoupling Tests")
    class ProficiencyAndMentoringTests {

        @Test
        @DisplayName("Should contain exactly 5 proficiency levels without MENTOR label")
        void shouldHaveFiveProficiencyLevels() {
            SkillProficiency[] values = SkillProficiency.values();
            assertThat(values).containsExactly(
                    SkillProficiency.BEGINNER,
                    SkillProficiency.INTERMEDIATE,
                    SkillProficiency.ADVANCED,
                    SkillProficiency.EXPERT,
                    SkillProficiency.MASTER
            );
        }

        @Test
        @DisplayName("Should decouple mentoring capability from proficiency level")
        void shouldDecoupleMentoringFromProficiency() {
            UUID userId = UUID.randomUUID();
            VolunteerProfile profile = new VolunteerProfile(userId, AvailabilityType.WEEKENDS);
            Skill skill = new Skill("Web Development", SkillCategory.IT_DIGITAL, "Coding");

            // A beginner can mentor (e.g. peer onboarding)
            VolunteerSkill beginnerMentor = new VolunteerSkill(profile, skill, SkillProficiency.BEGINNER, true);
            assertThat(beginnerMentor.getProficiency()).isEqualTo(SkillProficiency.BEGINNER);
            assertThat(beginnerMentor.isCanMentor()).isTrue();

            // A master can choose NOT to mentor
            VolunteerSkill masterNonMentor = new VolunteerSkill(profile, skill, SkillProficiency.MASTER, false);
            assertThat(masterNonMentor.getProficiency()).isEqualTo(SkillProficiency.MASTER);
            assertThat(masterNonMentor.isCanMentor()).isFalse();
        }

        @Test
        @DisplayName("Should reject null fields on VolunteerSkill")
        void shouldRejectNullFieldsOnVolunteerSkill() {
            UUID userId = UUID.randomUUID();
            VolunteerProfile profile = new VolunteerProfile(userId, AvailabilityType.WEEKENDS);
            Skill skill = new Skill("Plumbing", SkillCategory.DIY_CRAFTS, "Pipes");

            assertThatThrownBy(() -> new VolunteerSkill(null, skill, SkillProficiency.INTERMEDIATE, false))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Volunteer profile must not be null");

            assertThatThrownBy(() -> new VolunteerSkill(profile, null, SkillProficiency.INTERMEDIATE, false))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Skill must not be null");

            assertThatThrownBy(() -> new VolunteerSkill(profile, skill, null, false))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Skill proficiency must not be null");
        }
    }

    @Nested
    @DisplayName("VolunteerProfile Domain Tests")
    class VolunteerProfileTests {

        @Test
        @DisplayName("Should create volunteer profile with valid userId and default active state")
        void shouldCreateProfile() {
            UUID userId = UUID.randomUUID();
            VolunteerProfile profile = new VolunteerProfile(userId, AvailabilityType.FLEXIBLE);
            profile.setBio("Passionate community volunteer with teaching experience");
            profile.setLocation(GeoLocation.of(48.8566, 2.3522, "Paris", "FR"));

            assertThat(profile.getUserId()).isEqualTo(userId);
            assertThat(profile.getAvailability()).isEqualTo(AvailabilityType.FLEXIBLE);
            assertThat(profile.getBio()).isEqualTo("Passionate community volunteer with teaching experience");
            assertThat(profile.isActive()).isTrue();
            assertThat(profile.getTravelRadiusKm()).isEqualTo(VolunteerProfile.DEFAULT_TRAVEL_RADIUS_KM);
            assertThat(profile.getLocation().getCity()).isEqualTo("Paris");
            assertThat(profile.getSkills()).isEmpty();
        }

        @Test
        @DisplayName("Should validate travel radius invariants")
        void shouldValidateTravelRadius() {
            UUID userId = UUID.randomUUID();
            VolunteerProfile profile = new VolunteerProfile(userId, AvailabilityType.FLEXIBLE);

            assertThat(profile.getTravelRadiusKm()).isEqualTo(10);

            profile.setTravelRadiusKm(25);
            assertThat(profile.getTravelRadiusKm()).isEqualTo(25);

            profile.setTravelRadiusKm(null);
            assertThat(profile.getTravelRadiusKm()).isEqualTo(10);

            assertThatThrownBy(() -> profile.setTravelRadiusKm(0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("positive integer");

            assertThatThrownBy(() -> profile.setTravelRadiusKm(-5))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("positive integer");
        }

        @Test
        @DisplayName("Should reject null userId on profile")
        void shouldRejectNullUserId() {
            assertThatThrownBy(() -> new VolunteerProfile(null, AvailabilityType.EVENINGS))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("User ID must not be null");
        }

        @Test
        @DisplayName("Should add skills and reject duplicates on profile")
        void shouldManageSkillsOnProfile() {
            UUID userId = UUID.randomUUID();
            VolunteerProfile profile = new VolunteerProfile(userId, AvailabilityType.FLEXIBLE);
            Skill skill1 = new Skill("First Aid", SkillCategory.HEALTH_WELLBEING, "Emergency aid");
            Skill skill2 = new Skill("Math Tutoring", SkillCategory.EDUCATION_TUTORING, "Tutoring");

            profile.addSkill(skill1, SkillProficiency.ADVANCED, true);
            profile.addSkill(skill2, SkillProficiency.INTERMEDIATE, false);

            assertThat(profile.getSkills()).hasSize(2);

            // Adding same skill again should throw IllegalStateException
            assertThatThrownBy(() -> profile.addSkill(skill1, SkillProficiency.EXPERT, true))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("already associated");

            // Removing skill
            profile.removeSkill(skill1);
            assertThat(profile.getSkills()).hasSize(1);
            assertThat(profile.getSkills().get(0).getSkill().getName()).isEqualTo("Math Tutoring");
        }
    }

    @Nested
    @DisplayName("VolunteerOpportunity Domain Tests")
    class VolunteerOpportunityTests {

        @Test
        @DisplayName("Should create opportunity with capacity, default enrolled count 0 and DRAFT status")
        void shouldCreateValidOpportunity() {
            UUID organizerId = UUID.randomUUID();
            VolunteerOpportunity opportunity = new VolunteerOpportunity("Ramadan Meal Prep", organizerId, 10);

            assertThat(opportunity.getTitle()).isEqualTo("Ramadan Meal Prep");
            assertThat(opportunity.getOrganizerId()).isEqualTo(organizerId);
            assertThat(opportunity.getCapacity()).isEqualTo(10);
            assertThat(opportunity.getEnrolledCount()).isEqualTo(0);
            assertThat(opportunity.getStatus()).isEqualTo(OpportunityStatus.DRAFT);
        }

        @Test
        @DisplayName("Should reject blank or oversized title")
        void shouldRejectInvalidTitle() {
            UUID organizerId = UUID.randomUUID();
            assertThatThrownBy(() -> new VolunteerOpportunity("", organizerId, 5))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("title must not be blank");

            String longTitle = "T".repeat(VolunteerOpportunity.MAX_TITLE_LENGTH + 1);
            assertThatThrownBy(() -> new VolunteerOpportunity(longTitle, organizerId, 5))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("title exceeds maximum length");
        }

        @Test
        @DisplayName("Should enforce capacity >= 1 invariant")
        void shouldEnforceCapacityMinimum() {
            UUID organizerId = UUID.randomUUID();
            assertThatThrownBy(() -> new VolunteerOpportunity("Title", organizerId, 0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("capacity must be at least 1");

            assertThatThrownBy(() -> new VolunteerOpportunity("Title", organizerId, -3))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("capacity must be at least 1");

            assertThatThrownBy(() -> new VolunteerOpportunity("Title", organizerId, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("capacity must be at least 1");
        }

        @Test
        @DisplayName("Should enforce enrolledCount invariants (>= 0 and <= capacity)")
        void shouldEnforceEnrolledCountInvariants() {
            UUID organizerId = UUID.randomUUID();
            VolunteerOpportunity opportunity = new VolunteerOpportunity("Title", organizerId, 5);

            assertThatThrownBy(() -> opportunity.setEnrolledCount(-1))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Enrolled count cannot be negative");

            assertThatThrownBy(() -> opportunity.setEnrolledCount(6))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Enrolled count (6) cannot exceed capacity (5)");

            // Capacity cannot be reduced below current enrolled count
            opportunity.setEnrolledCount(4);
            assertThatThrownBy(() -> opportunity.setCapacity(3))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("cannot be less than current enrolled count");
        }

        @Test
        @DisplayName("Should safely increment and decrement enrolledCount and auto-manage FILLED state")
        void shouldIncrementAndDecrementEnrolledSafely() {
            UUID organizerId = UUID.randomUUID();
            VolunteerOpportunity opp = new VolunteerOpportunity("Soup Kitchen", organizerId, 2);
            opp.setStatus(OpportunityStatus.OPEN);

            // Increment to 1
            opp.incrementEnrolled();
            assertThat(opp.getEnrolledCount()).isEqualTo(1);
            assertThat(opp.getStatus()).isEqualTo(OpportunityStatus.OPEN);

            // Increment to 2 (capacity reached -> FILLED)
            opp.incrementEnrolled();
            assertThat(opp.getEnrolledCount()).isEqualTo(2);
            assertThat(opp.getStatus()).isEqualTo(OpportunityStatus.FILLED);

            // Increment beyond capacity -> throws
            assertThatThrownBy(opp::incrementEnrolled)
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("capacity reached (2)");

            // Decrement back to 1 (FILLED -> OPEN)
            opp.decrementEnrolled();
            assertThat(opp.getEnrolledCount()).isEqualTo(1);
            assertThat(opp.getStatus()).isEqualTo(OpportunityStatus.OPEN);

            // Decrement to 0
            opp.decrementEnrolled();
            assertThat(opp.getEnrolledCount()).isEqualTo(0);

            // Decrement below 0 -> throws
            assertThatThrownBy(opp::decrementEnrolled)
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("enrolled count is already 0");
        }

        @Test
        @DisplayName("Should validate date sequence (start date <= end date)")
        void shouldValidateDates() {
            UUID organizerId = UUID.randomUUID();
            VolunteerOpportunity opp = new VolunteerOpportunity("Event", organizerId, 5);

            Instant start = Instant.now().plus(2, ChronoUnit.DAYS);
            Instant end = Instant.now().plus(5, ChronoUnit.DAYS);

            opp.setStartDate(start);
            opp.setEndDate(end);

            assertThat(opp.getStartDate()).isEqualTo(start);
            assertThat(opp.getEndDate()).isEqualTo(end);

            // Setting invalid end date before start date
            Instant earlierEnd = Instant.now().plus(1, ChronoUnit.DAYS);
            assertThatThrownBy(() -> opp.setEndDate(earlierEnd))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("End date cannot be before start date");
        }
    }

    @Nested
    @DisplayName("VolunteerApplication Domain Tests")
    class VolunteerApplicationTests {

        @Test
        @DisplayName("Should create application with APPLIED status and current timestamp")
        void shouldCreateApplication() {
            UUID organizerId = UUID.randomUUID();
            VolunteerOpportunity opp = new VolunteerOpportunity("Setup", organizerId, 3);
            VolunteerProfile profile = new VolunteerProfile(UUID.randomUUID(), AvailabilityType.WEEKENDS);

            VolunteerApplication app = new VolunteerApplication(opp, profile);
            app.setNotes("I have 3 years of experience in facility setup.");

            assertThat(app.getOpportunity()).isEqualTo(opp);
            assertThat(app.getVolunteer()).isEqualTo(profile);
            assertThat(app.getStatus()).isEqualTo(ApplicationStatus.APPLIED);
            assertThat(app.getAppliedAt()).isNotNull();
            assertThat(app.getNotes()).isEqualTo("I have 3 years of experience in facility setup.");
        }

        @Test
        @DisplayName("Should reject null opportunity or volunteer profile")
        void shouldRejectNullRelations() {
            UUID organizerId = UUID.randomUUID();
            VolunteerOpportunity opp = new VolunteerOpportunity("Setup", organizerId, 3);
            VolunteerProfile profile = new VolunteerProfile(UUID.randomUUID(), AvailabilityType.WEEKENDS);

            assertThatThrownBy(() -> new VolunteerApplication(null, profile))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Opportunity must not be null");

            assertThatThrownBy(() -> new VolunteerApplication(opp, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Volunteer profile must not be null");
        }

        @Test
        @DisplayName("Should reject notes exceeding maximum length")
        void shouldRejectNotesTooLong() {
            UUID organizerId = UUID.randomUUID();
            VolunteerOpportunity opp = new VolunteerOpportunity("Setup", organizerId, 3);
            VolunteerProfile profile = new VolunteerProfile(UUID.randomUUID(), AvailabilityType.WEEKENDS);

            VolunteerApplication app = new VolunteerApplication(opp, profile);
            String longNotes = "N".repeat(VolunteerApplication.MAX_NOTES_LENGTH + 1);

            assertThatThrownBy(() -> app.setNotes(longNotes))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Notes exceed maximum length");
        }
    }
}
