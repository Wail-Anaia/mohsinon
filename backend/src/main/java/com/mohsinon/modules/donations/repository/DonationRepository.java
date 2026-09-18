package com.mohsinon.modules.donations.repository;

import com.mohsinon.modules.donations.domain.Donation;
import com.mohsinon.modules.donations.domain.DonationCategory;
import com.mohsinon.modules.donations.domain.DonationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DonationRepository extends JpaRepository<Donation, UUID> {

    Page<Donation> findByStatus(DonationStatus status, Pageable pageable);

    Page<Donation> findByStatusAndCategory(DonationStatus status, DonationCategory category, Pageable pageable);

    Page<Donation> findByStatusAndLocationCityIgnoreCase(DonationStatus status, String city, Pageable pageable);

    Page<Donation> findByDonorId(UUID donorId, Pageable pageable);

    Page<Donation> findByBeneficiaryId(UUID beneficiaryId, Pageable pageable);

    Page<Donation> findByMosqueId(UUID mosqueId, Pageable pageable);

    List<Donation> findByDonorId(UUID donorId);

    Optional<Donation> findByIdAndStatus(UUID id, DonationStatus status);

    @Query("SELECT d FROM Donation d WHERE d.status = :status AND d.location.latitude BETWEEN :minLat AND :maxLat AND d.location.longitude BETWEEN :minLon AND :maxLon")
    Page<Donation> findByStatusAndBoundingBox(
            @Param("status") DonationStatus status,
            @Param("minLat") double minLat,
            @Param("maxLat") double maxLat,
            @Param("minLon") double minLon,
            @Param("maxLon") double maxLon,
            Pageable pageable
    );
}
