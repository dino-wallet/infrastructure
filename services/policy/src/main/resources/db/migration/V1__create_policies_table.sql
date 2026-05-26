CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE policies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id VARCHAR(255) NOT NULL,
    insurer_name VARCHAR(255) NOT NULL,
    insurer_logo_url VARCHAR(500),
    policy_type VARCHAR(50) NOT NULL,
    policy_number VARCHAR(100),
    start_date DATE,
    end_date DATE,
    annual_premium_centimes BIGINT,
    franchise_centimes BIGINT,
    document_url VARCHAR(500),
    anonymized_summary TEXT,
    vehicle_brand VARCHAR(100),
    vehicle_model VARCHAR(100),
    vehicle_plate VARCHAR(50),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE policy_coverages (
    policy_id UUID NOT NULL REFERENCES policies(id) ON DELETE CASCADE,
    coverage VARCHAR(255) NOT NULL
);

CREATE TABLE policy_exclusions (
    policy_id UUID NOT NULL REFERENCES policies(id) ON DELETE CASCADE,
    exclusion VARCHAR(255) NOT NULL
);

CREATE INDEX idx_policies_user_id ON policies(user_id);
CREATE INDEX idx_policies_end_date ON policies(end_date);
