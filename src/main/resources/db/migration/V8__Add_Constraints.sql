ALTER TABLE events ADD CONSTRAINT fk_events_metadata FOREIGN KEY (metadata_id) REFERENCES metadata(id);
ALTER TABLE events ADD CONSTRAINT fk_events_data FOREIGN KEY (data_id) REFERENCES data(id);

ALTER TABLE data ADD CONSTRAINT fk_data_customer_profile FOREIGN KEY (customer_profile_id) REFERENCES customer_profile(id);
ALTER TABLE data ADD CONSTRAINT fk_data_fincrime_data FOREIGN KEY (fincrime_data_id) REFERENCES fincrime_data(id);
ALTER TABLE data ADD CONSTRAINT fk_data_case_data FOREIGN KEY (case_data_id) REFERENCES case_data(id);

ALTER TABLE customer_profile ADD CONSTRAINT fk_customer_profile_data FOREIGN KEY (data_id) REFERENCES data(id);
ALTER TABLE fincrime_data ADD CONSTRAINT fk_fincrime_data_data FOREIGN KEY (data_id) REFERENCES data(id);
ALTER TABLE case_data ADD CONSTRAINT fk_case_data_data FOREIGN KEY (data_id) REFERENCES data(id);
