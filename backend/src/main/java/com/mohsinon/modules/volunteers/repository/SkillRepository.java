package com.mohsinon.modules.volunteers.repository;

import com.mohsinon.modules.volunteers.domain.Skill;
import com.mohsinon.modules.volunteers.domain.SkillCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SkillRepository extends JpaRepository<Skill, UUID> {

    List<Skill> findByCategory(SkillCategory category);

    List<Skill> findByCategoryAndActiveTrue(SkillCategory category);

    List<Skill> findByActiveTrue();

    Optional<Skill> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);
}
