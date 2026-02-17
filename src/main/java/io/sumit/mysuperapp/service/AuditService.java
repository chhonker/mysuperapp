package io.sumit.mysuperapp.service;

import io.sumit.mysuperapp.entity.AuditEntity;
import io.sumit.mysuperapp.entity.AuditStatus;
import io.sumit.mysuperapp.repository.AuditRepository;
import io.sumit.mysuperapp.util.ErrorClassifier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {

    private final AuditRepository auditRepository;
    private final ErrorClassifier errorClassifier;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveAuditLog(String eventId, String payload, AuditStatus status) {
        try {
            AuditEntity auditEntity = AuditEntity.builder()
                    .eventId(eventId)
                    .payload(payload)
                    .status(status)
                    .createdAt(Instant.now())
                    .updatedAt(Instant.now())
                    .retryAttempts(0)
                    .build();
            auditRepository.save(auditEntity);
            log.info("Audit log saved for eventId: {}", eventId);
        } catch (Exception e) {
            log.error("Failed to save audit log for eventId: {}", eventId, e);
        }
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateAuditLog(String eventId, AuditStatus status, Throwable error) {
        try {
            Optional<AuditEntity> auditEntityOptional = auditRepository.findByEventId(eventId);
            if (auditEntityOptional.isPresent()) {
                AuditEntity auditEntity = auditEntityOptional.get();
                auditEntity.setStatus(status);
                auditEntity.setUpdatedAt(Instant.now());
                
                if (error != null) {
                    auditEntity.setErrorMessage(error.getMessage());
                    
                    StringWriter sw = new StringWriter();
                    PrintWriter pw = new PrintWriter(sw);
                    error.printStackTrace(pw);
                    auditEntity.setStackTrace(sw.toString());
                    
                    auditEntity.setErrorType(errorClassifier.classify(error).toString());
                    
                    // Increment retry attempts if it's a retry scenario (logic can be adjusted)
                    // For now, just incrementing
                    auditEntity.setRetryAttempts(auditEntity.getRetryAttempts() + 1);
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
