package com.mohsinon.modules.volunteers.repository;

import com.mohsinon.modules.volunteers.domain.OpportunityStatus;
import com.mohsinon.modules.volunteers.domain.VolunteerOpportunity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface VolunteerOpportunityRepository extends JpaRepository<VolunteerOpportunity, UUID> {

    Page<VolunteerOpportunity> findByStatus(OpportunityStatus status, Pageable pageable);

    Page<VolunteerOpportunity> findByOrganizerId(UUID organizerId, Pageable pageable);

    Page<VolunteerOpportunity> findByMosqueId(UUID mosqueId, Pageable pageable);

    Page<VolunteerOpportunity> findByLocationCityIgnoreCase(String city, Pageable pageable);

    Page<VolunteerOpportunity> findByStatusAndMosqueId(OpportunityStatus status, UUID mosqueId, Pageable pageable);

    Page<VolunteerOpportunity> findByRequiredSkillId(UUID skillId, Pageable pageable);

    Optional<VolunteerOpportunity> findByIdAndStatus(UUID id, OpportunityStatus status);
}
