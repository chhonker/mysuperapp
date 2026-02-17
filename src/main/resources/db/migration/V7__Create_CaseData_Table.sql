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
