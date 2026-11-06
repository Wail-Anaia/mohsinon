package com.mohsinon.modules.volunteers.repository;

import com.mohsinon.modules.volunteers.domain.AvailabilityType;
import com.mohsinon.modules.volunteers.domain.VolunteerProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface VolunteerProfileRepository extends JpaRepository<VolunteerProfile, UUID> {

    Optional<VolunteerProfile> findByUserId(UUID userId);

    boolean existsByUserId(UUID userId);

    Page<VolunteerProfile> findByAvailability(AvailabilityType availability, Pageable pageable);

    Page<VolunteerProfile> findByLocationCityIgnoreCase(String city, Pageable pageable);
}
