package com.mohsinon.modules.volunteers.repository;

import com.mohsinon.modules.volunteers.domain.ApplicationStatus;
import com.mohsinon.modules.volunteers.domain.VolunteerApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VolunteerApplicationRepository extends JpaRepository<VolunteerApplication, UUID> {

    Page<VolunteerApplication> findByOpportunityId(UUID opportunityId, Pageable pageable);

    Page<VolunteerApplication> findByVolunteerId(UUID volunteerId, Pageable pageable);

    Optional<VolunteerApplication> findByOpportunityIdAndVolunteerId(UUID opportunityId, UUID volunteerId);

    boolean existsByOpportunityIdAndVolunteerId(UUID opportunityId, UUID volunteerId);

    List<VolunteerApplication> findByOpportunityIdAndStatus(UUID opportunityId, ApplicationStatus status);

    long countByOpportunityIdAndStatus(UUID opportunityId, ApplicationStatus status);
}
