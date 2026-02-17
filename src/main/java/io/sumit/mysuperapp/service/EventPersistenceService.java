package io.sumit.mysuperapp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.sumit.mysuperapp.avro.*;
import io.sumit.mysuperapp.entity.*;
import io.sumit.mysuperapp.repository.EventRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Slf4j
public class EventPersistenceService {

    private final EventRepository eventRepository;
    private final ObjectMapper objectMapper;
    private final AuditService auditService;
    private final RetryService retryService;
    private final MeterRegistry meterRegistry;

    private final Counter eventReceivedCounter;
    private final Counter eventProcessedCounter;
    private final Counter eventFailedCounter;
    private final Timer eventProcessingTimer;

    public EventPersistenceService(EventRepository eventRepository,
                                   ObjectMapper objectMapper,
                                   AuditService auditService,
                                   RetryService retryService,
                                   MeterRegistry meterRegistry) {
        this.eventRepository = eventRepository;
        this.objectMapper = objectMapper;
        this.auditService = auditService;
        this.retryService = retryService;
        this.meterRegistry = meterRegistry;

        this.eventReceivedCounter = Counter.builder("events.received")
                .description("Total number of events received")
                .register(meterRegistry);
        this.eventProcessedCounter = Counter.builder("events.processed")
                .description("Total number of events successfully processed")
                .register(meterRegistry);
        this.eventFailedCounter = Counter.builder("events.failed")
                .description("Total number of events failed processing")
                .register(meterRegistry);
        this.eventProcessingTimer = Timer.builder("events.processing.time")
                .description("Time taken to process an event")
                .register(meterRegistry);
    }

    @Transactional(rollbackFor = Exception.class)
    public EventEntity saveEvent(Event event, String fcKey, String changeCategory, String changeType) {
        String eventId = event.getMetadata().getId().toString();
        eventReceivedCounter.increment();
        
        return eventProcessingTimer.record(() -> {
            try {
                // Save audit log (requires_new transaction)
                auditService.saveAuditLog(eventId, event.toString(), AuditStatus.RECEIVED);

                // Execute business logic with retry
                EventEntity savedEvent = retryService.executeWithRetry(() -> {
                    // Convert Avro objects to entities
                    MetadataEntity metadataEntity = convertMetadata(event.getMetadata());
                    CustomerProfileEntity customerProfileEntity = convertCustomerProfile(event.getData().getCustomerProfile());
                    FincrimeDataEntity fincrimeDataEntity = convertFincrimeData(event.getData().getFincrimeData());
                    CaseDataEntity caseDataEntity = convertCaseData(event.getData().getCaseData());

                    // Create Data entity
                    DataEntity dataEntity = DataEntity.builder()
                            .customerProfile(customerProfileEntity)
                            .fincrimeData(fincrimeDataEntity)
                            .caseData(caseDataEntity)
                            .build();

                    // Set bidirectional relationships
                    customerProfileEntity.setData(dataEntity);
                    fincrimeDataEntity.setData(dataEntity);
                    caseDataEntity.setData(dataEntity);

                    // Create Event entity
                    EventEntity eventEntity = EventEntity.builder()
                            .eventId(eventId)
                            .createdAt(metadataEntity.getCreatedAt())
                            .changeCategory(changeCategory)
                            .changeType(changeType)
                            .fcKey(fcKey)
                            .metadata(metadataEntity)
                            .data(dataEntity)
                            .build();

                    // Set bidirectional relationships
                    metadataEntity.setEvent(eventEntity);
                    dataEntity.setEvent(eventEntity);

                    // Save event (cascade will save all related entities)
                    EventEntity saved = eventRepository.save(eventEntity);
                    log.info("Saved event with id: {} and eventId: {}", saved.getId(), saved.getEventId());
                    return saved;
                });
                
                // Update audit log status to PROCESSED
                auditService.updateAuditLog(eventId, AuditStatus.PROCESSED, null);
                eventProcessedCounter.increment();
                
                return savedEvent;
            } catch (Exception e) {
                log.error("Error saving event: {}", e.getMessage(), e);
                // Update audit log status to FAILED
                auditService.updateAuditLog(eventId, AuditStatus.FAILED, e);
                eventFailedCounter.increment();
                throw new RuntimeException("Failed to save event", e);
            }
        });
    }

    private MetadataEntity convertMetadata(Metadata metadata) {
        Instant createdAt = metadata.getCreatedAt();
        return MetadataEntity.builder()
                .metadataId(metadata.getId().toString())
                .createdAt(createdAt != null ? createdAt : Instant.now())
                .createdAtStr(metadata.getCreatedAtStr().toString())
                .correlationId(metadata.getCorrelationId().toString())
                .source(metadata.getSource().toString())
                .eventType(metadata.getEventType().toString())
                .eventCategory(metadata.getEventCategory().toString())
                .schemaVersion(metadata.getSchemaVersion().toString())
                .producer(metadata.getProducer().toString())
                .traceId(metadata.getTraceId().toString())
                .priority(metadata.getPriority() != null ? metadata.getPriority().toString() : null)
                .build();
    }

    private CustomerProfileEntity convertCustomerProfile(CustomerProfile customerProfile) {
        return CustomerProfileEntity.builder()
                .customerId(customerProfile.getCustomerId().toString())
                .firstName(customerProfile.getFirstName().toString())
                .lastName(customerProfile.getLastName().toString())
                .dateOfBirth(customerProfile.getDateOfBirth().toString())
                .gender(customerProfile.getGender().toString())
                .email(customerProfile.getEmail().toString())
                .phoneNumber(customerProfile.getPhoneNumber().toString())
                .address(customerProfile.getAddress().toString())
                .nationality(customerProfile.getNationality().toString())
                .kycStatus(customerProfile.getKycStatus().toString())
                .riskLevel(customerProfile.getRiskLevel().toString())
                .build();
    }

    private FincrimeDataEntity convertFincrimeData(FincrimeData fincrimeData) {
        String watchlistHitsJson = null;
        try {
            List<String> watchlistHits = fincrimeData.getWatchlistHits();
            if (watchlistHits != null && !watchlistHits.isEmpty()) {
                watchlistHitsJson = objectMapper.writeValueAsString(watchlistHits);
            }
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize watchlistHits: {}", e.getMessage());
        }

        Instant transactionDate = fincrimeData.getTransactionDate();
        return FincrimeDataEntity.builder()
                .transactionId(fincrimeData.getTransactionId().toString())
                .transactionAmount(fincrimeData.getTransactionAmount())
                .transactionCurrency(fincrimeData.getTransactionCurrency().toString())
                .transactionDate(transactionDate != null ? transactionDate : Instant.now())
                .transactionDateStr(fincrimeData.getTransactionDateStr().toString())
                .transactionType(fincrimeData.getTransactionType().toString())
                .suspicionScore(fincrimeData.getSuspicionScore())
                .alertGenerated(fincrimeData.getAlertGenerated())
                .watchlistHits(watchlistHitsJson)
                .location(fincrimeData.getLocation().toString())
                .channel(fincrimeData.getChannel().toString())
                .build();
    }

    private CaseDataEntity convertCaseData(CaseData caseData) {
        String relatedTransactionsJson = null;
        String commentsJson = null;
        try {
            List<String> relatedTransactions = caseData.getRelatedTransactions();
            if (relatedTransactions != null && !relatedTransactions.isEmpty()) {
                relatedTransactionsJson = objectMapper.writeValueAsString(relatedTransactions);
            }
            List<String> comments = caseData.getComments();
            if (comments != null && !comments.isEmpty()) {
                commentsJson = objectMapper.writeValueAsString(comments);
            }
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize array fields: {}", e.getMessage());
        }

        Instant openedAt = caseData.getOpenedAt();
        Instant lastUpdated = caseData.getLastUpdated();
        return CaseDataEntity.builder()
                .caseId(caseData.getCaseId().toString())
                .caseStatus(caseData.getCaseStatus().toString())
                .caseType(caseData.getCaseType().toString())
                .assignedTo(caseData.getAssignedTo().toString())
                .openedAt(openedAt != null ? openedAt : Instant.now())
                .openedAtStr(caseData.getOpenedAtStr().toString())
                .lastUpdated(lastUpdated != null ? lastUpdated : Instant.now())
                .lastUpdatedStr(caseData.getLastUpdatedStr().toString())
                .resolution(caseData.getResolution() != null ? caseData.getResolution().toString() : null)
                .priorityLevel(caseData.getPriorityLevel().toString())
                .relatedTransactions(relatedTransactionsJson)
                .comments(commentsJson)
                .build();
    }
}
