package io.sumit.mysuperapp.service;

import io.sumit.mysuperapp.entity.AuditEntity;
import io.sumit.mysuperapp.entity.AuditStatus;
import io.sumit.mysuperapp.repository.AuditRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {

    private final AuditRepository auditRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveAuditLog(String eventId, String payload, AuditStatus status) {
        try {
            AuditEntity auditEntity = AuditEntity.builder()
                    .eventId(eventId)
                    .payload(payload)
                    .status(status)
                    .createdAt(Instant.now())
                    .updatedAt(Instant.now())
                    .build();
            auditRepository.save(auditEntity);
            log.info("Audit log saved for eventId: {}", eventId);
        } catch (Exception e) {
            log.error("Failed to save audit log for eventId: {}", eventId, e);
        }
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateAuditLog(String eventId, AuditStatus status, String errorMessage) {
        try {
            Optional<AuditEntity> auditEntityOptional = auditRepository.findByEventId(eventId);
            if (auditEntityOptional.isPresent()) {
                AuditEntity auditEntity = auditEntityOptional.get();
                auditEntity.setStatus(status);
                auditEntity.setUpdatedAt(Instant.now());
                if (errorMessage != null) {
                    // Append error message to payload or handle separately. 
                    // For now, appending to payload for simplicity if it's not too large, 
                    // or we could add an error message field.
                    String currentPayload = auditEntity.getPayload();
                    if (currentPayload != null) {
                        auditEntity.setPayload(currentPayload + "\nError: " + errorMessage);
                    } else {
                        auditEntity.setPayload("Error: " + errorMessage);
                    }
                }
                auditRepository.save(auditEntity);
                log.info("Audit log updated for eventId: {} with status: {}", eventId, status);
            } else {
                log.warn("Audit log not found for eventId: {}", eventId);
            }
        } catch (Exception e) {
            log.error("Failed to update audit log for eventId: {}", eventId, e);
        }
    }
}
