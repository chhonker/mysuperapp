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
