package com.mohsinon.modules.mosques.repository;

import com.mohsinon.modules.mosques.domain.Mosque;
import com.mohsinon.modules.mosques.domain.MosqueStatus;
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
public interface MosqueRepository extends JpaRepository<Mosque, UUID> {

    Page<Mosque> findByStatus(MosqueStatus status, Pageable pageable);

    Page<Mosque> findByStatusAndLocationCityIgnoreCase(MosqueStatus status, String city, Pageable pageable);

    Page<Mosque> findByLocationCityIgnoreCase(String city, Pageable pageable);

    boolean existsByNameIgnoreCaseAndLocationCityIgnoreCase(String name, String city);

    List<Mosque> findByRegisteredBy(UUID registeredBy);

    Optional<Mosque> findByIdAndStatus(UUID id, MosqueStatus status);

    @Query("SELECT m FROM Mosque m WHERE m.status = :status AND m.location.latitude BETWEEN :minLat AND :maxLat AND m.location.longitude BETWEEN :minLon AND :maxLon")
    Page<Mosque> findByStatusAndBoundingBox(
            @Param("status") MosqueStatus status,
            @Param("minLat") double minLat,
            @Param("maxLat") double maxLat,
            @Param("minLon") double minLon,
            @Param("maxLon") double maxLon,
            Pageable pageable
    );
}
