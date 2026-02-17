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
