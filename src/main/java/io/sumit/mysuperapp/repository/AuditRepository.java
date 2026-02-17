package io.sumit.mysuperapp.repository;

import io.sumit.mysuperapp.entity.AuditEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AuditRepository extends JpaRepository<AuditEntity, Long> {
    Optional<AuditEntity> findByEventId(String eventId);
}
