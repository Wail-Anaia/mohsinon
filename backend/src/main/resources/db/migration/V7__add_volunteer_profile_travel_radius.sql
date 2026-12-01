-- =====================================================================
-- MOHSINON DATABASE SCHEMA - MIGRATION V7
-- Module: Volunteers & Community Engagement (Travel Radius)
-- =====================================================================

ALTER TABLE volunteer_profiles
    ADD COLUMN travel_radius_km INT NOT NULL DEFAULT 10;

ALTER TABLE volunteer_profiles
    ADD CONSTRAINT chk_volunteer_profile_travel_radius CHECK (travel_radius_km > 0);
