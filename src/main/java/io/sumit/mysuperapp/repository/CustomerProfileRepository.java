package io.sumit.mysuperapp.repository;

import io.sumit.mysuperapp.entity.CustomerProfileEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerProfileRepository extends JpaRepository<CustomerProfileEntity, Long> {

    Optional<CustomerProfileEntity> findByCustomerId(String customerId);

    Page<CustomerProfileEntity> findAll(Pageable pageable);

    Page<CustomerProfileEntity> findByRiskLevel(String riskLevel, Pageable pageable);

    Page<CustomerProfileEntity> findByKycStatus(String kycStatus, Pageable pageable);
}

