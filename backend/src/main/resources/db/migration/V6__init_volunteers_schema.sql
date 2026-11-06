-- =====================================================================
-- MOHSINON DATABASE SCHEMA - MIGRATION V6
-- Module: Volunteers & Community Engagement (Entities & Skills Taxonomy)
-- =====================================================================

-- 1. Skills Taxonomy Table
CREATE TABLE IF NOT EXISTS skills (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    category VARCHAR(30) NOT NULL,
    description VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_skills_category ON skills(category);
CREATE INDEX IF NOT EXISTS idx_skills_active ON skills(active);

-- 2. Volunteer Profiles Table
CREATE TABLE IF NOT EXISTS volunteer_profiles (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE,
    bio VARCHAR(1000),
    availability VARCHAR(30) NOT NULL DEFAULT 'FLEXIBLE',
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    city VARCHAR(100),
    country_code VARCHAR(3),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_volunteer_profiles_user_id FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_volunteer_profiles_user_id ON volunteer_profiles(user_id);
CREATE INDEX IF NOT EXISTS idx_volunteer_profiles_availability ON volunteer_profiles(availability);
CREATE INDEX IF NOT EXISTS idx_volunteer_profiles_city ON volunteer_profiles(city);
CREATE INDEX IF NOT EXISTS idx_volunteer_profiles_location ON volunteer_profiles(latitude, longitude);

-- 3. Volunteer Skills Association Table
CREATE TABLE IF NOT EXISTS volunteer_skills (
    id UUID PRIMARY KEY,
    volunteer_profile_id UUID NOT NULL,
    skill_id UUID NOT NULL,
    proficiency VARCHAR(30) NOT NULL DEFAULT 'BEGINNER',
    can_mentor BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_volunteer_skills_profile_skill UNIQUE (volunteer_profile_id, skill_id),
    CONSTRAINT fk_volunteer_skills_profile_id FOREIGN KEY (volunteer_profile_id) REFERENCES volunteer_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_volunteer_skills_skill_id FOREIGN KEY (skill_id) REFERENCES skills(id)
);

CREATE INDEX IF NOT EXISTS idx_volunteer_skills_profile_id ON volunteer_skills(volunteer_profile_id);
CREATE INDEX IF NOT EXISTS idx_volunteer_skills_skill_id ON volunteer_skills(skill_id);

-- 4. Volunteer Opportunities Table
CREATE TABLE IF NOT EXISTS volunteer_opportunities (
    id UUID PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    description VARCHAR(2000),
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    organizer_id UUID NOT NULL,
    mosque_id UUID,
    capacity INT NOT NULL DEFAULT 1,
    enrolled_count INT NOT NULL DEFAULT 0,
    start_date TIMESTAMP WITH TIME ZONE,
    end_date TIMESTAMP WITH TIME ZONE,
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    city VARCHAR(100),
    country_code VARCHAR(3),
    required_skill_id UUID,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT chk_volunteer_opp_capacity CHECK (capacity >= 1),
    CONSTRAINT chk_volunteer_opp_enrolled CHECK (enrolled_count >= 0 AND enrolled_count <= capacity),
    CONSTRAINT fk_volunteer_opp_organizer_id FOREIGN KEY (organizer_id) REFERENCES users(id),
    CONSTRAINT fk_volunteer_opp_mosque_id FOREIGN KEY (mosque_id) REFERENCES mosques(id),
    CONSTRAINT fk_volunteer_opp_required_skill FOREIGN KEY (required_skill_id) REFERENCES skills(id)
);

CREATE INDEX IF NOT EXISTS idx_volunteer_opp_status ON volunteer_opportunities(status);
CREATE INDEX IF NOT EXISTS idx_volunteer_opp_organizer_id ON volunteer_opportunities(organizer_id);
CREATE INDEX IF NOT EXISTS idx_volunteer_opp_mosque_id ON volunteer_opportunities(mosque_id);
CREATE INDEX IF NOT EXISTS idx_volunteer_opp_city ON volunteer_opportunities(city);
CREATE INDEX IF NOT EXISTS idx_volunteer_opp_location ON volunteer_opportunities(latitude, longitude);
CREATE INDEX IF NOT EXISTS idx_volunteer_opp_required_skill ON volunteer_opportunities(required_skill_id);

-- 5. Volunteer Applications Table
CREATE TABLE IF NOT EXISTS volunteer_applications (
    id UUID PRIMARY KEY,
    opportunity_id UUID NOT NULL,
    volunteer_id UUID NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'APPLIED',
    applied_at TIMESTAMP WITH TIME ZONE NOT NULL,
    reviewed_at TIMESTAMP WITH TIME ZONE,
    reviewer_id UUID,
    notes VARCHAR(1000),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_volunteer_applications_opp_volunteer UNIQUE (opportunity_id, volunteer_id),
    CONSTRAINT fk_volunteer_apps_opp_id FOREIGN KEY (opportunity_id) REFERENCES volunteer_opportunities(id) ON DELETE CASCADE,
    CONSTRAINT fk_volunteer_apps_volunteer_id FOREIGN KEY (volunteer_id) REFERENCES volunteer_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_volunteer_apps_reviewer_id FOREIGN KEY (reviewer_id) REFERENCES users(id)
);

CREATE INDEX IF NOT EXISTS idx_volunteer_apps_opp_id ON volunteer_applications(opportunity_id);
CREATE INDEX IF NOT EXISTS idx_volunteer_apps_volunteer_id ON volunteer_applications(volunteer_id);
CREATE INDEX IF NOT EXISTS idx_volunteer_apps_status ON volunteer_applications(status);

-- 6. Initial Seed for Standard Skills Taxonomy
INSERT INTO skills (id, name, category, description, active, created_at, updated_at, version) VALUES
    ('b0000000-0000-0000-0000-000000000001', 'Carpentry & Woodwork', 'DIY_CRAFTS', 'Woodworking, repairs, furniture building and restoration', TRUE, NOW(), NOW(), 0),
    ('b0000000-0000-0000-0000-000000000002', 'Electrical Repairs', 'DIY_CRAFTS', 'Basic residential and facility electrical repairs and troubleshooting', TRUE, NOW(), NOW(), 0),
    ('b0000000-0000-0000-0000-000000000003', 'Plumbing', 'DIY_CRAFTS', 'Plumbing fixes, leak repair, and pipe installation', TRUE, NOW(), NOW(), 0),
    ('b0000000-0000-0000-0000-000000000004', 'Web Development', 'IT_DIGITAL', 'Frontend and backend web development for community initiatives', TRUE, NOW(), NOW(), 0),
    ('b0000000-0000-0000-0000-000000000005', 'Graphic Design', 'IT_DIGITAL', 'Posters, social media graphics, and community publication design', TRUE, NOW(), NOW(), 0),
    ('b0000000-0000-0000-0000-000000000006', 'IT Support', 'IT_DIGITAL', 'Hardware troubleshooting, OS installation, and network setup', TRUE, NOW(), NOW(), 0),
    ('b0000000-0000-0000-0000-000000000007', 'Quran & Tajweed', 'EDUCATION_TUTORING', 'Teaching Quranic recitation and rules of Tajweed', TRUE, NOW(), NOW(), 0),
    ('b0000000-0000-0000-0000-000000000008', 'Arabic Tutoring', 'EDUCATION_TUTORING', 'Modern Standard Arabic and classical Arabic language tutoring', TRUE, NOW(), NOW(), 0),
    ('b0000000-0000-0000-0000-000000000009', 'Math Tutoring', 'EDUCATION_TUTORING', 'Elementary, middle, and high school mathematics tutoring', TRUE, NOW(), NOW(), 0),
    ('b0000000-0000-0000-0000-000000000010', 'First Aid', 'HEALTH_WELLBEING', 'CPR, basic first aid, and emergency medical assistance', TRUE, NOW(), NOW(), 0),
    ('b0000000-0000-0000-0000-000000000011', 'Elderly Care & Companionship', 'HEALTH_WELLBEING', 'Visiting, assisting, and supporting elderly community members', TRUE, NOW(), NOW(), 0),
    ('b0000000-0000-0000-0000-000000000012', 'English-Arabic Translation', 'LANGUAGE_TRANSLATION', 'Bilingual document translation and live interpretation', TRUE, NOW(), NOW(), 0),
    ('b0000000-0000-0000-0000-000000000013', 'French-Arabic Translation', 'LANGUAGE_TRANSLATION', 'Translation and interpretation between French and Arabic', TRUE, NOW(), NOW(), 0),
    ('b0000000-0000-0000-0000-000000000014', 'Event Logistics', 'LOGISTICS_MAINTENANCE', 'Setup, tear-down, staging, and logistics coordination for events', TRUE, NOW(), NOW(), 0),
    ('b0000000-0000-0000-0000-000000000015', 'Facility Maintenance', 'LOGISTICS_MAINTENANCE', 'General maintenance and deep cleaning for community hubs and mosques', TRUE, NOW(), NOW(), 0),
    ('b0000000-0000-0000-0000-000000000016', 'Driving & Transportation', 'LOGISTICS_MAINTENANCE', 'Driving supplies, donations, and passengers for community drives', TRUE, NOW(), NOW(), 0),
    ('b0000000-0000-0000-0000-000000000017', 'Community Meal Preparation', 'FOOD_CATERING', 'Cooking and preparing large batch meals for iftars and soup kitchens', TRUE, NOW(), NOW(), 0),
    ('b0000000-0000-0000-0000-000000000018', 'Food Packaging', 'FOOD_CATERING', 'Sorting, packing, and boxing food packages for delivery', TRUE, NOW(), NOW(), 0),
    ('b0000000-0000-0000-0000-000000000019', 'Event Coordination', 'ADMIN_MANAGEMENT', 'Planning schedules, managing vendor contacts, and organizing volunteers', TRUE, NOW(), NOW(), 0),
    ('b0000000-0000-0000-0000-000000000020', 'Bookkeeping', 'ADMIN_MANAGEMENT', 'Financial records, expense tracking, and basic accounting', TRUE, NOW(), NOW(), 0),
    ('b0000000-0000-0000-0000-000000000021', 'Youth Mentoring', 'SOCIAL_FAMILY', 'Guidance, extracurricular activities, and life coaching for youth', TRUE, NOW(), NOW(), 0),
    ('b0000000-0000-0000-0000-000000000022', 'Family Support', 'SOCIAL_FAMILY', 'Assisting families in need with resources, counseling, and social support', TRUE, NOW(), NOW(), 0)
ON CONFLICT (name) DO NOTHING;
