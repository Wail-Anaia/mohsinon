package com.mohsinon.modules.mosques.domain;

import com.mohsinon.core.domain.GeoLocation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MosqueTest {

    @Test
    @DisplayName("Should create mosque with minimal required fields and default PENDING_VERIFICATION status")
    void minimalMosqueCreation() {
        UUID registeredBy = UUID.randomUUID();
        GeoLocation location = GeoLocation.of(48.8566, 2.3522, "Paris", "FR");

        Mosque mosque = new Mosque("Grande Mosquée de Paris", "2bis Place du Puits de l'Ermite", location, registeredBy);

        assertThat(mosque.getName()).isEqualTo("Grande Mosquée de Paris");
        assertThat(mosque.getAddress()).isEqualTo("2bis Place du Puits de l'Ermite");
        assertThat(mosque.getLocation()).isEqualTo(location);
        assertThat(mosque.getRegisteredBy()).isEqualTo(registeredBy);
        assertThat(mosque.getStatus()).isEqualTo(MosqueStatus.PENDING_VERIFICATION);
        assertThat(mosque.isVerified()).isFalse();
        assertThat(mosque.getVerifiedBy()).isNull();
        assertThat(mosque.getVerifiedAt()).isNull();
        assertThat(mosque.getDescription()).isNull();
        assertThat(mosque.getCapacity()).isNull();
    }

    @Test
    @DisplayName("Should create mosque with full parameters")
    void fullMosqueCreation() {
        UUID registeredBy = UUID.randomUUID();
        GeoLocation location = GeoLocation.of(48.8566, 2.3522, "Paris", "FR");

        Mosque mosque = new Mosque(
                "Grande Mosquée de Paris",
                "Mosquée historique et centre culturel",
                "2bis Place du Puits de l'Ermite",
                "5ème Arrondissement",
                "75005",
                location,
                1000,
                "+33145359733",
                "contact@grandemosqueedeparis.fr",
                "https://www.grandemosqueedeparis.fr",
                registeredBy
        );

        assertThat(mosque.getName()).isEqualTo("Grande Mosquée de Paris");
        assertThat(mosque.getDescription()).isEqualTo("Mosquée historique et centre culturel");
        assertThat(mosque.getAddress()).isEqualTo("2bis Place du Puits de l'Ermite");
        assertThat(mosque.getNeighborhood()).isEqualTo("5ème Arrondissement");
        assertThat(mosque.getPostalCode()).isEqualTo("75005");
        assertThat(mosque.getLocation()).isEqualTo(location);
        assertThat(mosque.getCapacity()).isEqualTo(1000);
        assertThat(mosque.getContactPhone()).isEqualTo("+33145359733");
        assertThat(mosque.getContactEmail()).isEqualTo("contact@grandemosqueedeparis.fr");
        assertThat(mosque.getWebsite()).isEqualTo("https://www.grandemosqueedeparis.fr");
        assertThat(mosque.getRegisteredBy()).isEqualTo(registeredBy);
        assertThat(mosque.getStatus()).isEqualTo(MosqueStatus.PENDING_VERIFICATION);
    }

    @Test
    @DisplayName("Should validate name (not null, not blank, max 150 chars)")
    void validateName() {
        UUID userId = UUID.randomUUID();
        GeoLocation location = GeoLocation.of(48.8566, 2.3522, "Paris", "FR");

        assertThatThrownBy(() -> new Mosque(null, "Address", location, userId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("name must not be blank");

        assertThatThrownBy(() -> new Mosque("   ", "Address", location, userId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("name must not be blank");

        String tooLongName = "A".repeat(151);
        assertThatThrownBy(() -> new Mosque(tooLongName, "Address", location, userId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("name must not exceed 150 characters");
    }

    @Test
    @DisplayName("Should validate address (not null, not blank, max 255 chars)")
    void validateAddress() {
        UUID userId = UUID.randomUUID();
        GeoLocation location = GeoLocation.of(48.8566, 2.3522, "Paris", "FR");

        assertThatThrownBy(() -> new Mosque("Mosque Name", null, location, userId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Address must not be blank");

        assertThatThrownBy(() -> new Mosque("Mosque Name", "  ", location, userId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Address must not be blank");

        String tooLongAddress = "A".repeat(256);
        assertThatThrownBy(() -> new Mosque("Mosque Name", tooLongAddress, location, userId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Address must not exceed 255 characters");
    }

    @Test
    @DisplayName("Should validate description (max 1000 chars)")
    void validateDescription() {
        Mosque mosque = new Mosque("Mosque Name", "Address", null, UUID.randomUUID());
        String validDescription = "D".repeat(1000);
        mosque.setDescription(validDescription);
        assertThat(mosque.getDescription()).hasSize(1000);

        String tooLongDescription = "D".repeat(1001);
        assertThatThrownBy(() -> mosque.setDescription(tooLongDescription))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Description must not exceed 1000 characters");
    }

    @Test
    @DisplayName("Should validate capacity (must be > 0 if provided)")
    void validateCapacity() {
        Mosque mosque = new Mosque("Mosque Name", "Address", null, UUID.randomUUID());
        mosque.setCapacity(500);
        assertThat(mosque.getCapacity()).isEqualTo(500);

        assertThatThrownBy(() -> mosque.setCapacity(0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Capacity must be greater than zero");

        assertThatThrownBy(() -> mosque.setCapacity(-10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Capacity must be greater than zero");
    }

    @Test
    @DisplayName("Should validate registeredBy (not null)")
    void validateRegisteredBy() {
        GeoLocation location = GeoLocation.of(48.8566, 2.3522, "Paris", "FR");
        assertThatThrownBy(() -> new Mosque("Mosque Name", "Address", location, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("RegisteredBy user ID must not be null");
    }

    @Test
    @DisplayName("Should execute verify lifecycle correctly")
    void verifyLifecycle() {
        Mosque mosque = new Mosque("Mosque Name", "Address", null, UUID.randomUUID());
        UUID adminId = UUID.randomUUID();

        assertThatThrownBy(() -> mosque.verify(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Admin user ID must not be null");

        mosque.verify(adminId);

        assertThat(mosque.getStatus()).isEqualTo(MosqueStatus.VERIFIED);
        assertThat(mosque.isVerified()).isTrue();
        assertThat(mosque.getVerifiedBy()).isEqualTo(adminId);
        assertThat(mosque.getVerifiedAt()).isNotNull();
        assertThat(mosque.getVerifiedAt()).isBeforeOrEqualTo(Instant.now());
    }

    @Test
    @DisplayName("Should execute reject lifecycle correctly")
    void rejectLifecycle() {
        Mosque mosque = new Mosque("Mosque Name", "Address", null, UUID.randomUUID());
        UUID adminId = UUID.randomUUID();

        assertThatThrownBy(() -> mosque.reject(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Admin user ID must not be null");

        mosque.reject(adminId);

        assertThat(mosque.getStatus()).isEqualTo(MosqueStatus.REJECTED);
        assertThat(mosque.isVerified()).isFalse();
        assertThat(mosque.getVerifiedBy()).isEqualTo(adminId);
        assertThat(mosque.getVerifiedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should deactivate mosque")
    void deactivateLifecycle() {
        Mosque mosque = new Mosque("Mosque Name", "Address", null, UUID.randomUUID());
        mosque.verify(UUID.randomUUID());
        assertThat(mosque.isVerified()).isTrue();

        mosque.deactivate();

        assertThat(mosque.getStatus()).isEqualTo(MosqueStatus.INACTIVE);
        assertThat(mosque.isVerified()).isFalse();
    }
}
