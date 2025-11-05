package io.sumit.mysuperapp.api;

import io.sumit.mysuperapp.avro.*;
import io.sumit.mysuperapp.service.KafkaEventProducer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/events")
public class EventController {

    private final KafkaEventProducer producer;

    public EventController(KafkaEventProducer producer) {
        this.producer = producer;
    }

    @PostMapping
    public ResponseEntity<?> publish(@RequestBody Map<String, Object> body,
                                     @RequestHeader("changeCategory") String changeCategory,
                                     @RequestHeader("changeType") String changeType) {

        try {
            log.info("Received event publish request - ChangeCategory: {}, ChangeType: {}",
                    changeCategory, changeType);

            Metadata metadata = Metadata.newBuilder()
                    .setId(UUID.randomUUID().toString())
                    .setCreatedAt(Instant.ofEpochSecond(Instant.now().toEpochMilli()))
                    .setCreatedAtStr(Instant.now().toString())
                    .setCorrelationId(UUID.randomUUID().toString())
                    .setSource("mysuperapp")
                    .setEventType("FincrimeEvent")
                    .setEventCategory("FINCRIME")
                    .setSchemaVersion("1")
                    .setProducer("mysuperapp-api")
                    .setTraceId(UUID.randomUUID().toString())
                    .build();

            CustomerProfile customerProfile = CustomerProfile.newBuilder()
                    .setCustomerId((String) body.getOrDefault("customerId", "unknown"))
                    .setFirstName((String) body.getOrDefault("firstName", "John"))
                    .setLastName((String) body.getOrDefault("lastName", "Doe"))
                    .setDateOfBirth((String) body.getOrDefault("dateOfBirth", "1970-01-01"))
                    .setGender((String) body.getOrDefault("gender", "U"))
                    .setEmail((String) body.getOrDefault("email", "john.doe@example.com"))
                    .setPhoneNumber((String) body.getOrDefault("phoneNumber", "0000000000"))
                    .setAddress((String) body.getOrDefault("address", "N/A"))
                    .setNationality((String) body.getOrDefault("nationality", "N/A"))
                    .setKycStatus((String) body.getOrDefault("kycStatus", "UNKNOWN"))
                    .setRiskLevel((String) body.getOrDefault("riskLevel", "LOW"))
                    .build();

            FincrimeData fincrimeData = FincrimeData.newBuilder()
                    .setTransactionId((String) body.getOrDefault("transactionId", UUID.randomUUID().toString()))
                    .setTransactionAmount(Double.valueOf(String.valueOf(body.getOrDefault("transactionAmount", 0.0))))
                    .setTransactionCurrency((String) body.getOrDefault("transactionCurrency", "USD"))
                    .setTransactionDate(Instant.ofEpochSecond(Instant.now().toEpochMilli()))
                    .setTransactionDateStr(Instant.now().toString())
                    .setTransactionType((String) body.getOrDefault("transactionType", "PAYMENT"))
                    .setSuspicionScore(Double.valueOf(String.valueOf(body.getOrDefault("suspicionScore", 0.0))))
                    .setAlertGenerated(Boolean.valueOf(String.valueOf(body.getOrDefault("alertGenerated", false))))
                    .setWatchlistHits(java.util.Collections.emptyList())
                    .setLocation((String) body.getOrDefault("location", "N/A"))
                    .setChannel((String) body.getOrDefault("channel", "N/A"))
                    .build();

            CaseData caseData = CaseData.newBuilder()
                    .setCaseId((String) body.getOrDefault("caseId", UUID.randomUUID().toString()))
                    .setCaseStatus((String) body.getOrDefault("caseStatus", "OPEN"))
                    .setCaseType((String) body.getOrDefault("caseType", "INVESTIGATION"))
                    .setAssignedTo((String) body.getOrDefault("assignedTo", "N/A"))
                    .setOpenedAt(Instant.ofEpochSecond(Instant.now().toEpochMilli()))
                    .setOpenedAtStr(Instant.now().toString())
                    .setLastUpdated(Instant.ofEpochSecond(Instant.now().toEpochMilli()))
                    .setLastUpdatedStr(Instant.now().toString())
                    .setResolution(null)
                    .setPriorityLevel((String) body.getOrDefault("priorityLevel", "LOW"))
                    .setRelatedTransactions(java.util.Collections.emptyList())
                    .setComments(java.util.Collections.emptyList())
                    .build();

            Data data = Data.newBuilder()
                    .setCustomerProfile(customerProfile)
                    .setFincrimeData(fincrimeData)
                    .setCaseData(caseData)
                    .build();

            Event event = Event.newBuilder()
                    .setMetadata(metadata)
                    .setData(data)
                    .build();

            producer.send(new FcKey(UUID.randomUUID().toString()), event, changeCategory, changeType);
            return ResponseEntity.accepted().build();
        } catch (Exception e) {
            log.error("Failed to publish event: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to publish event", "message", e.getMessage()));
        }

    }
} 