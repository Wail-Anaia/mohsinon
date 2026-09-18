package com.mohsinon.modules.donations.repository;

import com.mohsinon.core.domain.GeoLocation;
import com.mohsinon.modules.donations.domain.Donation;
import com.mohsinon.modules.donations.domain.DonationCategory;
import com.mohsinon.modules.donations.domain.DonationStatus;
import com.mohsinon.modules.donations.domain.ItemCondition;
import com.mohsinon.modules.donations.domain.PickupMode;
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
class DonationRepositoryTest {

    @Autowired
    private DonationRepository donationRepository;

    @Test
    @DisplayName("Should save and find donation by ID with embedded GeoLocation")
    void shouldSaveAndFindDonationById() {
        UUID donorId = UUID.randomUUID();
        UUID mosqueId = UUID.randomUUID();
        GeoLocation location = GeoLocation.of(48.8566, 2.3522, "Paris", "FR");

        Donation donation = new Donation(
                "Winter Clothes Bundle",
                "Warm jackets and scarves in good condition",
                DonationCategory.CLOTHES,
                ItemCondition.GOOD,
                PickupMode.MOSQUE_RELAY,
                3,
                "items",
                location,
                donorId,
                mosqueId
        );

        Donation saved = donationRepository.save(donation);
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getVersion()).isNotNull();

        Optional<Donation> retrieved = donationRepository.findById(saved.getId());
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().getTitle()).isEqualTo("Winter Clothes Bundle");
        assertThat(retrieved.get().getCategory()).isEqualTo(DonationCategory.CLOTHES);
        assertThat(retrieved.get().getStatus()).isEqualTo(DonationStatus.DRAFT);
        assertThat(retrieved.get().getLocation().getCity()).isEqualTo("Paris");
        assertThat(retrieved.get().getDonorId()).isEqualTo(donorId);
        assertThat(retrieved.get().getMosqueId()).isEqualTo(mosqueId);
    }

    @Test
    @DisplayName("Should find donations by status with pagination")
    void shouldFindByStatus() {
        UUID donorId = UUID.randomUUID();

        Donation d1 = new Donation("Draft Item", DonationCategory.FOOD, donorId);
        donationRepository.save(d1);

        Donation d2 = new Donation("Available Item 1", DonationCategory.BOOKS, donorId);
        d2.publish();
        donationRepository.save(d2);

        Donation d3 = new Donation("Available Item 2", DonationCategory.CLOTHES, donorId);
        d3.publish();
        donationRepository.save(d3);

        Page<Donation> availablePage = donationRepository.findByStatus(DonationStatus.AVAILABLE, PageRequest.of(0, 10));
        assertThat(availablePage.getTotalElements()).isEqualTo(2);
        assertThat(availablePage.getContent()).allMatch(d -> d.getStatus() == DonationStatus.AVAILABLE);

        Page<Donation> draftPage = donationRepository.findByStatus(DonationStatus.DRAFT, PageRequest.of(0, 10));
        assertThat(draftPage.getTotalElements()).isEqualTo(1);
        assertThat(draftPage.getContent().get(0).getTitle()).isEqualTo("Draft Item");
    }

    @Test
    @DisplayName("Should find donations by status and category")
    void shouldFindByStatusAndCategory() {
        UUID donorId = UUID.randomUUID();

        Donation food = new Donation("Canned Goods", DonationCategory.FOOD, donorId);
        food.publish();
        donationRepository.save(food);

        Donation clothes = new Donation("Winter Jacket", DonationCategory.CLOTHES, donorId);
        clothes.publish();
        donationRepository.save(clothes);

        Page<Donation> foodResult = donationRepository.findByStatusAndCategory(
                DonationStatus.AVAILABLE, DonationCategory.FOOD, PageRequest.of(0, 10));
        assertThat(foodResult.getTotalElements()).isEqualTo(1);
        assertThat(foodResult.getContent().get(0).getTitle()).isEqualTo("Canned Goods");

        Page<Donation> clothesResult = donationRepository.findByStatusAndCategory(
                DonationStatus.AVAILABLE, DonationCategory.CLOTHES, PageRequest.of(0, 10));
        assertThat(clothesResult.getTotalElements()).isEqualTo(1);
        assertThat(clothesResult.getContent().get(0).getTitle()).isEqualTo("Winter Jacket");
    }

    @Test
    @DisplayName("Should find donations by status and city case-insensitively")
    void shouldFindByStatusAndCityCaseInsensitively() {
        UUID donorId = UUID.randomUUID();

        Donation d1 = new Donation("Paris Item", "Description", DonationCategory.FURNITURE,
                ItemCondition.GOOD, PickupMode.DIRECT, 1, "piece",
                GeoLocation.of(48.85, 2.35, "Paris", "FR"), donorId, null);
        d1.publish();
        donationRepository.save(d1);

        Donation d2 = new Donation("Lyon Item", "Description", DonationCategory.FURNITURE,
                ItemCondition.GOOD, PickupMode.DIRECT, 1, "piece",
                GeoLocation.of(45.75, 4.85, "Lyon", "FR"), donorId, null);
        d2.publish();
        donationRepository.save(d2);

        Page<Donation> parisResult = donationRepository.findByStatusAndLocationCityIgnoreCase(
                DonationStatus.AVAILABLE, "paris", PageRequest.of(0, 10));
        assertThat(parisResult.getTotalElements()).isEqualTo(1);
        assertThat(parisResult.getContent().get(0).getTitle()).isEqualTo("Paris Item");

        Page<Donation> lyonResult = donationRepository.findByStatusAndLocationCityIgnoreCase(
                DonationStatus.AVAILABLE, "LYON", PageRequest.of(0, 10));
        assertThat(lyonResult.getTotalElements()).isEqualTo(1);
        assertThat(lyonResult.getContent().get(0).getTitle()).isEqualTo("Lyon Item");
    }

    @Test
    @DisplayName("Should find donations by donorId")
    void shouldFindByDonorId() {
        UUID donor1 = UUID.randomUUID();
        UUID donor2 = UUID.randomUUID();

        Donation d1 = new Donation("Donor1 Item 1", DonationCategory.BOOKS, donor1);
        Donation d2 = new Donation("Donor1 Item 2", DonationCategory.FOOD, donor1);
        Donation d3 = new Donation("Donor2 Item 1", DonationCategory.CLOTHES, donor2);

        donationRepository.saveAll(List.of(d1, d2, d3));

        List<Donation> donor1Donations = donationRepository.findByDonorId(donor1);
        assertThat(donor1Donations).hasSize(2);
        assertThat(donor1Donations).extracting(Donation::getTitle)
                .containsExactlyInAnyOrder("Donor1 Item 1", "Donor1 Item 2");

        Page<Donation> donor2Page = donationRepository.findByDonorId(donor2, PageRequest.of(0, 10));
        assertThat(donor2Page.getTotalElements()).isEqualTo(1);
        assertThat(donor2Page.getContent().get(0).getTitle()).isEqualTo("Donor2 Item 1");
    }

    @Test
    @DisplayName("Should find donations by beneficiaryId")
    void shouldFindByBeneficiaryId() {
        UUID donorId = UUID.randomUUID();
        UUID beneficiary1 = UUID.randomUUID();
        UUID beneficiary2 = UUID.randomUUID();

        Donation d1 = new Donation("Reserved for B1", DonationCategory.BOOKS, donorId);
        d1.publish();
        d1.reserve(beneficiary1);

        Donation d2 = new Donation("Reserved for B2", DonationCategory.FOOD, donorId);
        d2.publish();
        d2.reserve(beneficiary2);

        donationRepository.saveAll(List.of(d1, d2));

        Page<Donation> b1Page = donationRepository.findByBeneficiaryId(beneficiary1, PageRequest.of(0, 10));
        assertThat(b1Page.getTotalElements()).isEqualTo(1);
        assertThat(b1Page.getContent().get(0).getTitle()).isEqualTo("Reserved for B1");
    }

    @Test
    @DisplayName("Should find donations by mosqueId")
    void shouldFindByMosqueId() {
        UUID donorId = UUID.randomUUID();
        UUID mosque1 = UUID.randomUUID();
        UUID mosque2 = UUID.randomUUID();

        Donation d1 = new Donation("Mosque1 Relay Item", "Desc", DonationCategory.FOOD,
                ItemCondition.NOT_APPLICABLE, PickupMode.MOSQUE_RELAY, 1, "kg",
                null, donorId, mosque1);

        Donation d2 = new Donation("Mosque2 Relay Item", "Desc", DonationCategory.CLOTHES,
                ItemCondition.GOOD, PickupMode.MOSQUE_RELAY, 2, "items",
                null, donorId, mosque2);

        donationRepository.saveAll(List.of(d1, d2));

        Page<Donation> mosque1Page = donationRepository.findByMosqueId(mosque1, PageRequest.of(0, 10));
        assertThat(mosque1Page.getTotalElements()).isEqualTo(1);
        assertThat(mosque1Page.getContent().get(0).getTitle()).isEqualTo("Mosque1 Relay Item");
    }

    @Test
    @DisplayName("Should find donations within bounding box")
    void shouldFindByBoundingBox() {
        UUID donorId = UUID.randomUUID();

        // Paris donation ~ Lat 48.8566, Lon 2.3522
        Donation parisDonation = new Donation("Paris Furniture", "Table", DonationCategory.FURNITURE,
                ItemCondition.GOOD, PickupMode.DIRECT, 1, "piece",
                GeoLocation.of(48.8566, 2.3522, "Paris", "FR"), donorId, null);
        parisDonation.publish();
        donationRepository.save(parisDonation);

        // Lyon donation ~ Lat 45.7640, Lon 4.8357
        Donation lyonDonation = new Donation("Lyon Furniture", "Chair", DonationCategory.FURNITURE,
                ItemCondition.GOOD, PickupMode.DIRECT, 1, "piece",
                GeoLocation.of(45.7640, 4.8357, "Lyon", "FR"), donorId, null);
        lyonDonation.publish();
        donationRepository.save(lyonDonation);

        // Query Paris bounding box: lat [48.7, 49.0], lon [2.1, 2.5]
        Page<Donation> parisBox = donationRepository.findByStatusAndBoundingBox(
                DonationStatus.AVAILABLE, 48.7, 49.0, 2.1, 2.5, PageRequest.of(0, 10));

        assertThat(parisBox.getTotalElements()).isEqualTo(1);
        assertThat(parisBox.getContent().get(0).getTitle()).isEqualTo("Paris Furniture");
    }
}
