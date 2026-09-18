package com.mohsinon.modules.donations.domain;

import com.mohsinon.core.domain.GeoLocation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DonationTest {

    @Test
    @DisplayName("Should create donation with minimal required fields and defaults")
    void minimalDonationCreation() {
        UUID donorId = UUID.randomUUID();
        Donation donation = new Donation("Warm Winter Jacket", DonationCategory.CLOTHES, donorId);

        assertThat(donation.getTitle()).isEqualTo("Warm Winter Jacket");
        assertThat(donation.getCategory()).isEqualTo(DonationCategory.CLOTHES);
        assertThat(donation.getDonorId()).isEqualTo(donorId);
        assertThat(donation.getStatus()).isEqualTo(DonationStatus.DRAFT);
        assertThat(donation.getItemCondition()).isEqualTo(ItemCondition.GOOD);
        assertThat(donation.getPickupMode()).isEqualTo(PickupMode.DIRECT);
        assertThat(donation.getQuantity()).isEqualTo(1);
        assertThat(donation.getBeneficiaryId()).isNull();
        assertThat(donation.getMosqueId()).isNull();
        assertThat(donation.getLocation()).isNull();
        assertThat(donation.getPublishedAt()).isNull();
        assertThat(donation.getReservedAt()).isNull();
        assertThat(donation.getCompletedAt()).isNull();
        assertThat(donation.getCancelledAt()).isNull();
    }

    @Test
    @DisplayName("Should create donation with full parameters")
    void fullDonationCreation() {
        UUID donorId = UUID.randomUUID();
        UUID mosqueId = UUID.randomUUID();
        GeoLocation location = GeoLocation.of(48.8566, 2.3522, "Paris", "FR");

        Donation donation = new Donation(
                "Winter Blankets",
                "Set of 5 thick wool blankets, clean and warm",
                DonationCategory.CLOTHES,
                ItemCondition.LIKE_NEW,
                PickupMode.MOSQUE_RELAY,
                5,
                "pieces",
                location,
                donorId,
                mosqueId
        );

        assertThat(donation.getTitle()).isEqualTo("Winter Blankets");
        assertThat(donation.getDescription()).isEqualTo("Set of 5 thick wool blankets, clean and warm");
        assertThat(donation.getCategory()).isEqualTo(DonationCategory.CLOTHES);
        assertThat(donation.getItemCondition()).isEqualTo(ItemCondition.LIKE_NEW);
        assertThat(donation.getPickupMode()).isEqualTo(PickupMode.MOSQUE_RELAY);
        assertThat(donation.getQuantity()).isEqualTo(5);
        assertThat(donation.getUnit()).isEqualTo("pieces");
        assertThat(donation.getLocation()).isEqualTo(location);
        assertThat(donation.getDonorId()).isEqualTo(donorId);
        assertThat(donation.getMosqueId()).isEqualTo(mosqueId);
        assertThat(donation.getStatus()).isEqualTo(DonationStatus.DRAFT);
    }

    @Test
    @DisplayName("Should validate title (not null, not blank, max 150 chars)")
    void validateTitle() {
        UUID donorId = UUID.randomUUID();

        assertThatThrownBy(() -> new Donation(null, DonationCategory.FOOD, donorId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("title must not be blank");

        assertThatThrownBy(() -> new Donation("   ", DonationCategory.FOOD, donorId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("title must not be blank");

        String tooLongTitle = "T".repeat(151);
        assertThatThrownBy(() -> new Donation(tooLongTitle, DonationCategory.FOOD, donorId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("title must not exceed 150 characters");
    }

    @Test
    @DisplayName("Should validate description (max 1500 chars)")
    void validateDescription() {
        Donation donation = new Donation("Title", DonationCategory.FOOD, UUID.randomUUID());
        String validDesc = "D".repeat(1500);
        donation.setDescription(validDesc);
        assertThat(donation.getDescription()).hasSize(1500);

        String tooLongDesc = "D".repeat(1501);
        assertThatThrownBy(() -> donation.setDescription(tooLongDesc))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Description must not exceed 1500 characters");
    }

    @Test
    @DisplayName("Should validate quantity (must be > 0 and not null)")
    void validateQuantity() {
        Donation donation = new Donation("Title", DonationCategory.FOOD, UUID.randomUUID());

        donation.setQuantity(10);
        assertThat(donation.getQuantity()).isEqualTo(10);

        assertThatThrownBy(() -> donation.setQuantity(0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Quantity must be a positive integer");

        assertThatThrownBy(() -> donation.setQuantity(-5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Quantity must be a positive integer");

        assertThatThrownBy(() -> donation.setQuantity(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Quantity must be a positive integer");
    }

    @Test
    @DisplayName("Should validate donorId (not null)")
    void validateDonorId() {
        assertThatThrownBy(() -> new Donation("Title", DonationCategory.FOOD, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Donor ID must not be null");
    }

    @Test
    @DisplayName("Should validate unit (max 30 chars)")
    void validateUnit() {
        Donation donation = new Donation("Title", DonationCategory.FOOD, UUID.randomUUID());
        donation.setUnit("boxes");
        assertThat(donation.getUnit()).isEqualTo("boxes");

        String tooLongUnit = "U".repeat(31);
        assertThatThrownBy(() -> donation.setUnit(tooLongUnit))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unit must not exceed 30 characters");
    }

    @Test
    @DisplayName("Should validate non-null enums")
    void validateEnums() {
        Donation donation = new Donation("Title", DonationCategory.FOOD, UUID.randomUUID());

        assertThatThrownBy(() -> donation.setCategory(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Donation category must not be null");

        assertThatThrownBy(() -> donation.setStatus(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Donation status must not be null");

        assertThatThrownBy(() -> donation.setItemCondition(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Item condition must not be null");

        assertThatThrownBy(() -> donation.setPickupMode(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Pickup mode must not be null");
    }

    @Test
    @DisplayName("Should publish draft donation to available status")
    void publishLifecycle() {
        Donation donation = new Donation("Title", DonationCategory.FOOD, UUID.randomUUID());
        assertThat(donation.getStatus()).isEqualTo(DonationStatus.DRAFT);
        assertThat(donation.getPublishedAt()).isNull();

        donation.publish();

        assertThat(donation.getStatus()).isEqualTo(DonationStatus.AVAILABLE);
        assertThat(donation.getPublishedAt()).isNotNull();
        assertThat(donation.getPublishedAt()).isBeforeOrEqualTo(Instant.now());

        // Cannot publish again
        assertThatThrownBy(donation::publish)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Only DRAFT donations can be published");
    }

    @Test
    @DisplayName("Should reserve available donation for a beneficiary")
    void reserveLifecycle() {
        UUID donorId = UUID.randomUUID();
        UUID beneficiaryId = UUID.randomUUID();
        Donation donation = new Donation("Title", DonationCategory.FOOD, donorId);
        donation.publish();

        // Cannot reserve without beneficiary ID
        assertThatThrownBy(() -> donation.reserve(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Beneficiary user ID must not be null");

        // Donor cannot reserve their own donation
        assertThatThrownBy(() -> donation.reserve(donorId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Donor cannot reserve their own donation");

        donation.reserve(beneficiaryId);

        assertThat(donation.getStatus()).isEqualTo(DonationStatus.RESERVED);
        assertThat(donation.getBeneficiaryId()).isEqualTo(beneficiaryId);
        assertThat(donation.getReservedAt()).isNotNull();

        // Cannot reserve an already reserved donation
        assertThatThrownBy(() -> donation.reserve(UUID.randomUUID()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Only AVAILABLE donations can be reserved");
    }

    @Test
    @DisplayName("Should cancel reservation and return to available status")
    void cancelReservationLifecycle() {
        UUID donorId = UUID.randomUUID();
        UUID beneficiaryId = UUID.randomUUID();
        Donation donation = new Donation("Title", DonationCategory.FOOD, donorId);
        donation.publish();
        donation.reserve(beneficiaryId);

        donation.cancelReservation();

        assertThat(donation.getStatus()).isEqualTo(DonationStatus.AVAILABLE);
        assertThat(donation.getBeneficiaryId()).isNull();
        assertThat(donation.getReservedAt()).isNull();

        // Cannot cancel reservation when not reserved
        assertThatThrownBy(donation::cancelReservation)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Only RESERVED donations can have reservation cancelled");
    }

    @Test
    @DisplayName("Should complete donation from reserved status")
    void completeLifecycle() {
        UUID donorId = UUID.randomUUID();
        UUID beneficiaryId = UUID.randomUUID();
        Donation donation = new Donation("Title", DonationCategory.FOOD, donorId);
        donation.publish();
        donation.reserve(beneficiaryId);

        donation.complete();

        assertThat(donation.getStatus()).isEqualTo(DonationStatus.COMPLETED);
        assertThat(donation.getCompletedAt()).isNotNull();

        // Cannot complete again
        assertThatThrownBy(donation::complete)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Only RESERVED donations can be completed");
    }

    @Test
    @DisplayName("Should cancel donation with reason from draft/available/reserved status")
    void cancelLifecycle() {
        Donation d1 = new Donation("Title 1", DonationCategory.FOOD, UUID.randomUUID());
        d1.cancel("No longer needed");
        assertThat(d1.getStatus()).isEqualTo(DonationStatus.CANCELLED);
        assertThat(d1.getCancellationReason()).isEqualTo("No longer needed");
        assertThat(d1.getCancelledAt()).isNotNull();

        // Cannot cancel already cancelled
        assertThatThrownBy(() -> d1.cancel("Again"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Cannot cancel a donation that is already CANCELLED");

        // Cannot cancel completed donation
        UUID donor = UUID.randomUUID();
        Donation d2 = new Donation("Title 2", DonationCategory.FOOD, donor);
        d2.publish();
        d2.reserve(UUID.randomUUID());
        d2.complete();

        assertThatThrownBy(() -> d2.cancel("Late cancel"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Cannot cancel a donation that is already COMPLETED");
    }
}
