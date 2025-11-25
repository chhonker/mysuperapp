package io.sumit.mysuperapp.util;

import io.sumit.mysuperapp.avro.*;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public class EventBuilderUtil {

    /**
     * Builds a Metadata object with default values
     *
     * @return the built Metadata object
     */
    public static Metadata buildMetadata() {
        return Metadata.newBuilder()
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
    }

    /**
     * Builds a CustomerProfile object from request body
     *
     * @param body the request body map
     * @return the built CustomerProfile object
     */
    public static CustomerProfile buildCustomerProfile(Map<String, Object> body) {
        return CustomerProfile.newBuilder()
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
    }

    /**
     * Builds a FincrimeData object from request body
     *
     * @param body the request body map
     * @return the built FincrimeData object
     */
    public static FincrimeData buildFincrimeData(Map<String, Object> body) {
        return FincrimeData.newBuilder()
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
    }

    /**
     * Builds a CaseData object from request body
     *
     * @param body the request body map
     * @return the built CaseData object
     */
    public static CaseData buildCaseData(Map<String, Object> body) {
        return CaseData.newBuilder()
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
    }

    /**
     * Builds a Data object from CustomerProfile, FincrimeData, and CaseData
     *
     * @param customerProfile the customer profile
     * @param fincrimeData the fincrime data
     * @param caseData the case data
     * @return the built Data object
     */
    public static Data buildData(CustomerProfile customerProfile, FincrimeData fincrimeData, CaseData caseData) {
        return Data.newBuilder()
                .setCustomerProfile(customerProfile)
                .setFincrimeData(fincrimeData)
                .setCaseData(caseData)
                .build();
    }

    /**
     * Builds an Event object from Metadata and Data
     *
     * @param metadata the event metadata
     * @param data the event data
     * @return the built Event object
     */
    public static Event buildEvent(Metadata metadata, Data data) {
        return Event.newBuilder()
                .setMetadata(metadata)
                .setData(data)
                .build();
    }
}

