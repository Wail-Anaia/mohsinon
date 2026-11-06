package com.mohsinon.modules.volunteers.repository;

import com.mohsinon.modules.volunteers.domain.VolunteerSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VolunteerSkillRepository extends JpaRepository<VolunteerSkill, UUID> {

    List<VolunteerSkill> findByProfileId(UUID profileId);

    List<VolunteerSkill> findBySkillId(UUID skillId);

    Optional<VolunteerSkill> findByProfileIdAndSkillId(UUID profileId, UUID skillId);

    boolean existsByProfileIdAndSkillId(UUID profileId, UUID skillId);
}
