package com.mohsinon.modules.mosques.repository;

import com.mohsinon.core.domain.GeoLocation;
import com.mohsinon.modules.mosques.domain.Mosque;
import com.mohsinon.modules.mosques.domain.MosqueStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class MosqueRepositoryTest {

    @Autowired
    private MosqueRepository mosqueRepository;

    @Test
    @DisplayName("Should save and find mosque by ID with embedded GeoLocation")
    void shouldSaveAndFindMosqueById() {
        UUID userId = UUID.randomUUID();
        GeoLocation location = GeoLocation.of(48.8566, 2.3522, "Paris", "FR");

        Mosque mosque = new Mosque(
                "Grande Mosquée de Paris",
                "Mosquée historique",
                "2bis Place du Puits de l'Ermite",
                "5ème",
                "75005",
                location,
                1000,
                "+33145359733",
                "contact@grandemosqueedeparis.fr",
                "https://www.grandemosqueedeparis.fr",
                userId
        );

        Mosque saved = mosqueRepository.save(mosque);
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();

        Optional<Mosque> retrieved = mosqueRepository.findById(saved.getId());
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().getName()).isEqualTo("Grande Mosquée de Paris");
        assertThat(retrieved.get().getLocation().getCity()).isEqualTo("Paris");
        assertThat(retrieved.get().getLocation().getCountryCode()).isEqualTo("FR");
        assertThat(retrieved.get().getStatus()).isEqualTo(MosqueStatus.PENDING_VERIFICATION);
    }

    @Test
    @DisplayName("Should find mosques by status with pagination")
    void shouldFindMosquesByStatus() {
        UUID userId = UUID.randomUUID();

        Mosque m1 = new Mosque("Mosquée 1", "Rue 1", GeoLocation.of(48.85, 2.35, "Paris", "FR"), userId);
        m1.verify(UUID.randomUUID());
        mosqueRepository.save(m1);

        Mosque m2 = new Mosque("Mosquée 2", "Rue 2", GeoLocation.of(48.86, 2.36, "Paris", "FR"), userId);
        m2.verify(UUID.randomUUID());
        mosqueRepository.save(m2);

        Mosque m3 = new Mosque("Mosquée 3 (Pending)", "Rue 3", GeoLocation.of(45.75, 4.85, "Lyon", "FR"), userId);
        mosqueRepository.save(m3);

        Page<Mosque> verifiedPage = mosqueRepository.findByStatus(MosqueStatus.VERIFIED, PageRequest.of(0, 10));
        assertThat(verifiedPage.getTotalElements()).isEqualTo(2);
        assertThat(verifiedPage.getContent()).allMatch(m -> m.getStatus() == MosqueStatus.VERIFIED);

        Page<Mosque> pendingPage = mosqueRepository.findByStatus(MosqueStatus.PENDING_VERIFICATION, PageRequest.of(0, 10));
        assertThat(pendingPage.getTotalElements()).isEqualTo(1);
        assertThat(pendingPage.getContent().get(0).getName()).isEqualTo("Mosquée 3 (Pending)");
    }

    @Test
    @DisplayName("Should find mosques by status and city case-insensitively")
    void shouldFindByStatusAndCityCaseInsensitively() {
        UUID userId = UUID.randomUUID();

        Mosque m1 = new Mosque("Mosquée Paris", "Rue 1", GeoLocation.of(48.85, 2.35, "Paris", "FR"), userId);
        m1.verify(UUID.randomUUID());
        mosqueRepository.save(m1);

        Mosque m2 = new Mosque("Mosquée Lyon", "Rue 2", GeoLocation.of(45.75, 4.85, "Lyon", "FR"), userId);
        m2.verify(UUID.randomUUID());
        mosqueRepository.save(m2);

        Page<Mosque> parisResult = mosqueRepository.findByStatusAndLocationCityIgnoreCase(
                MosqueStatus.VERIFIED, "paris", PageRequest.of(0, 10));
        assertThat(parisResult.getTotalElements()).isEqualTo(1);
        assertThat(parisResult.getContent().get(0).getName()).isEqualTo("Mosquée Paris");

        Page<Mosque> lyonResult = mosqueRepository.findByStatusAndLocationCityIgnoreCase(
                MosqueStatus.VERIFIED, "LYON", PageRequest.of(0, 10));
        assertThat(lyonResult.getTotalElements()).isEqualTo(1);
        assertThat(lyonResult.getContent().get(0).getName()).isEqualTo("Mosquée Lyon");
    }

    @Test
    @DisplayName("Should check existence by name and city case-insensitively")
    void shouldCheckExistsByNameAndCity() {
        UUID userId = UUID.randomUUID();
        Mosque m1 = new Mosque("Mosquée Al-Fath", "Rue 1", GeoLocation.of(48.85, 2.35, "Paris", "FR"), userId);
        mosqueRepository.save(m1);

        boolean exists = mosqueRepository.existsByNameIgnoreCaseAndLocationCityIgnoreCase("mosquée al-fath", "PARIS");
        assertThat(exists).isTrue();

        boolean notExists = mosqueRepository.existsByNameIgnoreCaseAndLocationCityIgnoreCase("mosquée al-fath", "Marseille");
        assertThat(notExists).isFalse();
    }

    @Test
    @DisplayName("Should find mosques registered by specific user")
    void shouldFindByRegisteredBy() {
        UUID user1 = UUID.randomUUID();
        UUID user2 = UUID.randomUUID();

        Mosque m1 = new Mosque("Mosquée A", "Rue A", GeoLocation.of(48.85, 2.35, "Paris", "FR"), user1);
        Mosque m2 = new Mosque("Mosquée B", "Rue B", GeoLocation.of(48.86, 2.36, "Paris", "FR"), user1);
        Mosque m3 = new Mosque("Mosquée C", "Rue C", GeoLocation.of(45.75, 4.85, "Lyon", "FR"), user2);

        mosqueRepository.saveAll(List.of(m1, m2, m3));

        List<Mosque> user1Mosques = mosqueRepository.findByRegisteredBy(user1);
        assertThat(user1Mosques).hasSize(2);
        assertThat(user1Mosques).extracting(Mosque::getName).containsExactlyInAnyOrder("Mosquée A", "Mosquée B");

        List<Mosque> user2Mosques = mosqueRepository.findByRegisteredBy(user2);
        assertThat(user2Mosques).hasSize(1);
        assertThat(user2Mosques.get(0).getName()).isEqualTo("Mosquée C");
    }

    @Test
    @DisplayName("Should find mosques within bounding box")
    void shouldFindByBoundingBox() {
        UUID userId = UUID.randomUUID();

        // Paris area ~ Lat 48.85, Lon 2.35
        Mosque parisMosque = new Mosque("Mosquée Paris", "Rue 1", GeoLocation.of(48.8566, 2.3522, "Paris", "FR"), userId);
        parisMosque.verify(UUID.randomUUID());
        mosqueRepository.save(parisMosque);

        // Lyon area ~ Lat 45.75, Lon 4.85
        Mosque lyonMosque = new Mosque("Mosquée Lyon", "Rue 2", GeoLocation.of(45.7640, 4.8357, "Lyon", "FR"), userId);
        lyonMosque.verify(UUID.randomUUID());
        mosqueRepository.save(lyonMosque);

        // Query Paris bounding box: lat [48.7, 49.0], lon [2.1, 2.5]
        Page<Mosque> parisBox = mosqueRepository.findByStatusAndBoundingBox(
                MosqueStatus.VERIFIED, 48.7, 49.0, 2.1, 2.5, PageRequest.of(0, 10));

        assertThat(parisBox.getTotalElements()).isEqualTo(1);
        assertThat(parisBox.getContent().get(0).getName()).isEqualTo("Mosquée Paris");
    }
}
