package com.mohsinon.modules.volunteers.domain;

/**
 * Skill proficiency levels for volunteers.
 * Mentoring capability is explicitly decoupled from proficiency and represented
 * as a separate boolean flag (canMentor) on the VolunteerSkill association.
 */
public enum SkillProficiency {
    BEGINNER,
    INTERMEDIATE,
    ADVANCED,
    EXPERT,
    MASTER
}
