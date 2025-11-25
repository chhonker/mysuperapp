package io.sumit.mysuperapp.repository;

import io.sumit.mysuperapp.entity.EventEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface EventRepository extends JpaRepository<EventEntity, Long> {

    Optional<EventEntity> findByEventId(String eventId);

    Page<EventEntity> findAll(Pageable pageable);

    @Query("SELECT e FROM EventEntity e WHERE e.createdAt BETWEEN :startDate AND :endDate")
    Page<EventEntity> findByCreatedAtBetween(@Param("startDate") Instant startDate,
                                              @Param("endDate") Instant endDate,
                                              Pageable pageable);

    @Query("SELECT e FROM EventEntity e WHERE e.changeCategory = :changeCategory")
    Page<EventEntity> findByChangeCategory(@Param("changeCategory") String changeCategory, Pageable pageable);

    @Query("SELECT e FROM EventEntity e WHERE e.changeType = :changeType")
    Page<EventEntity> findByChangeType(@Param("changeType") String changeType, Pageable pageable);

    @Query("SELECT e FROM EventEntity e WHERE e.data.fincrimeData.transactionAmount >= :minAmount")
    Page<EventEntity> findByTransactionAmountGreaterThanEqual(@Param("minAmount") Double minAmount, Pageable pageable);
}

