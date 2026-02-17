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
