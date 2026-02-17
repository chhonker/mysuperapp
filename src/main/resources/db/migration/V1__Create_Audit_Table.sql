CREATE TABLE audit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id VARCHAR(255) NOT NULL UNIQUE,
    payload TEXT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    status VARCHAR(50),
    error_message TEXT,
    stack_trace TEXT,
    error_type VARCHAR(50),
    retry_attempts INT DEFAULT 0
);

CREATE INDEX idx_audit_event_id ON audit_log(event_id);
