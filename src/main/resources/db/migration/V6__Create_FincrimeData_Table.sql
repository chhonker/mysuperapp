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
