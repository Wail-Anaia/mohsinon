-- =====================================================================
-- MOHSINON DATABASE SCHEMA - MIGRATION V4
-- Module: Mosques & Local Hubs (Mosque Entities & Persistence)
-- =====================================================================

CREATE TABLE IF NOT EXISTS mosques (
    id UUID PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    description VARCHAR(1000),
    address VARCHAR(255) NOT NULL,
    neighborhood VARCHAR(100),
    postal_code VARCHAR(20),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    city VARCHAR(100),
    country_code VARCHAR(3),
    capacity INT,
    contact_phone VARCHAR(30),
    contact_email VARCHAR(255),
    website VARCHAR(255),
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING_VERIFICATION',
    registered_by UUID NOT NULL,
    verified_by UUID,
    verified_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_mosques_registered_by FOREIGN KEY (registered_by) REFERENCES users(id),
    CONSTRAINT fk_mosques_verified_by FOREIGN KEY (verified_by) REFERENCES users(id)
);

CREATE INDEX IF NOT EXISTS idx_mosques_status ON mosques(status);
CREATE INDEX IF NOT EXISTS idx_mosques_city ON mosques(city);
CREATE INDEX IF NOT EXISTS idx_mosques_status_city ON mosques(status, city);
CREATE INDEX IF NOT EXISTS idx_mosques_registered_by ON mosques(registered_by);
CREATE INDEX IF NOT EXISTS idx_mosques_location ON mosques(latitude, longitude);
