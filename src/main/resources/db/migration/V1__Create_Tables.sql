CREATE TABLE audit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id VARCHAR(255) NOT NULL UNIQUE,
    payload TEXT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    status VARCHAR(50)
);

CREATE INDEX idx_audit_event_id ON audit_log(event_id);

CREATE TABLE events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL,
    change_category VARCHAR(255),
    change_type VARCHAR(255),
    fc_key VARCHAR(255),
    metadata_id BIGINT NOT NULL,
    data_id BIGINT NOT NULL
);

CREATE TABLE metadata (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    metadata_id VARCHAR(255),
    created_at TIMESTAMP,
    created_at_str VARCHAR(255),
    correlation_id VARCHAR(255),
    source VARCHAR(255),
    event_type VARCHAR(255),
    event_category VARCHAR(255),
    schema_version VARCHAR(255),
    producer VARCHAR(255),
    trace_id VARCHAR(255),
    priority VARCHAR(255)
);

CREATE TABLE data (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_profile_id BIGINT,
    fincrime_data_id BIGINT,
    case_data_id BIGINT
);

CREATE TABLE customer_profile (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id VARCHAR(255),
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    date_of_birth VARCHAR(255),
    gender VARCHAR(255),
    email VARCHAR(255),
    phone_number VARCHAR(255),
    address VARCHAR(255),
    nationality VARCHAR(255),
    kyc_status VARCHAR(255),
    risk_level VARCHAR(255),
    data_id BIGINT
);

CREATE TABLE fincrime_data (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_id VARCHAR(255),
    transaction_amount DOUBLE,
    transaction_currency VARCHAR(255),
    transaction_date TIMESTAMP,
    transaction_date_str VARCHAR(255),
    transaction_type VARCHAR(255),
    suspicion_score DOUBLE,
    alert_generated BOOLEAN,
    watchlist_hits TEXT,
    location VARCHAR(255),
    channel VARCHAR(255),
    data_id BIGINT
);

CREATE TABLE case_data (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    case_id VARCHAR(255),
    case_status VARCHAR(255),
    case_type VARCHAR(255),
    assigned_to VARCHAR(255),
    opened_at TIMESTAMP,
    opened_at_str VARCHAR(255),
    last_updated TIMESTAMP,
    last_updated_str VARCHAR(255),
    resolution VARCHAR(255),
    priority_level VARCHAR(255),
    related_transactions TEXT,
    comments TEXT,
    data_id BIGINT
);

ALTER TABLE events ADD CONSTRAINT fk_events_metadata FOREIGN KEY (metadata_id) REFERENCES metadata(id);
ALTER TABLE events ADD CONSTRAINT fk_events_data FOREIGN KEY (data_id) REFERENCES data(id);

ALTER TABLE data ADD CONSTRAINT fk_data_customer_profile FOREIGN KEY (customer_profile_id) REFERENCES customer_profile(id);
ALTER TABLE data ADD CONSTRAINT fk_data_fincrime_data FOREIGN KEY (fincrime_data_id) REFERENCES fincrime_data(id);
ALTER TABLE data ADD CONSTRAINT fk_data_case_data FOREIGN KEY (case_data_id) REFERENCES case_data(id);

ALTER TABLE customer_profile ADD CONSTRAINT fk_customer_profile_data FOREIGN KEY (data_id) REFERENCES data(id);
ALTER TABLE fincrime_data ADD CONSTRAINT fk_fincrime_data_data FOREIGN KEY (data_id) REFERENCES data(id);
ALTER TABLE case_data ADD CONSTRAINT fk_case_data_data FOREIGN KEY (data_id) REFERENCES data(id);
