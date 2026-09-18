-- =====================================================================
-- MOHSINON DATABASE SCHEMA - MIGRATION V5
-- Module: Donations & Resource Sharing (Donation Entities & Persistence)
-- =====================================================================

CREATE TABLE IF NOT EXISTS donations (
    id UUID PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    description VARCHAR(1500),
    category VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    item_condition VARCHAR(30) NOT NULL DEFAULT 'GOOD',
    pickup_mode VARCHAR(30) NOT NULL DEFAULT 'DIRECT',
    quantity INT NOT NULL DEFAULT 1,
    unit VARCHAR(30),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    city VARCHAR(100),
    country_code VARCHAR(3),
    donor_id UUID NOT NULL,
    beneficiary_id UUID,
    mosque_id UUID,
    published_at TIMESTAMP WITH TIME ZONE,
    reserved_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    cancelled_at TIMESTAMP WITH TIME ZONE,
    cancellation_reason VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_donations_donor_id FOREIGN KEY (donor_id) REFERENCES users(id),
    CONSTRAINT fk_donations_beneficiary_id FOREIGN KEY (beneficiary_id) REFERENCES users(id),
    CONSTRAINT fk_donations_mosque_id FOREIGN KEY (mosque_id) REFERENCES mosques(id)
);

CREATE INDEX IF NOT EXISTS idx_donations_status ON donations(status);
CREATE INDEX IF NOT EXISTS idx_donations_category ON donations(category);
CREATE INDEX IF NOT EXISTS idx_donations_status_category ON donations(status, category);
CREATE INDEX IF NOT EXISTS idx_donations_donor_id ON donations(donor_id);
CREATE INDEX IF NOT EXISTS idx_donations_beneficiary_id ON donations(beneficiary_id);
CREATE INDEX IF NOT EXISTS idx_donations_mosque_id ON donations(mosque_id);
CREATE INDEX IF NOT EXISTS idx_donations_city ON donations(city);
CREATE INDEX IF NOT EXISTS idx_donations_location ON donations(latitude, longitude);
