package io.sumit.mysuperapp.repository;

import io.sumit.mysuperapp.entity.FincrimeDataEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FincrimeDataRepository extends JpaRepository<FincrimeDataEntity, Long> {

    Optional<FincrimeDataEntity> findByTransactionId(String transactionId);

    Page<FincrimeDataEntity> findAll(Pageable pageable);

    Page<FincrimeDataEntity> findByTransactionType(String transactionType, Pageable pageable);

    @Query("SELECT f FROM FincrimeDataEntity f WHERE f.transactionAmount >= :minAmount")
    Page<FincrimeDataEntity> findByTransactionAmountGreaterThanEqual(@Param("minAmount") Double minAmount, Pageable pageable);
}

