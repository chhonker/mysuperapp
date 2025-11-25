package io.sumit.mysuperapp.component;

import com.github.javafaker.Faker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Component
@Slf4j
public class EventDataGeneratorComponent {

    private final Faker faker;
    private final RestTemplate restTemplate;
    private final Random random;
    
    private static final String[] GENDERS = {"M", "F", "U"};
    private static final String[] KYC_STATUSES = {"VERIFIED", "PENDING", "REJECTED", "UNKNOWN"};
    private static final String[] RISK_LEVELS = {"LOW", "MEDIUM", "HIGH", "CRITICAL"};
    private static final String[] TRANSACTION_TYPES = {"PAYMENT", "TRANSFER", "WITHDRAWAL", "DEPOSIT", "REFUND"};
    private static final String[] CASE_STATUSES = {"OPEN", "IN_PROGRESS", "CLOSED", "RESOLVED", "PENDING"};
    private static final String[] CASE_TYPES = {"INVESTIGATION", "FRAUD", "COMPLIANCE", "SUSPICIOUS_ACTIVITY"};
    private static final String[] PRIORITY_LEVELS = {"LOW", "MEDIUM", "HIGH", "URGENT"};
    private static final String[] CHANGE_CATEGORIES = {"CREATE", "UPDATE", "DELETE"};
    private static final String[] CHANGE_TYPES = {"CUSTOMER", "TRANSACTION", "CASE"};

    public EventDataGeneratorComponent(RestTemplateBuilder restTemplateBuilder) {
        this.faker = new Faker();
        this.restTemplate = restTemplateBuilder.build();
        this.random = new Random();
    }

    /**
     * Generates random event data using Java Faker
     *
     * @return Map containing random event data
     */
    public Map<String, Object> generateRandomEventData() {
        Map<String, Object> eventData = new HashMap<>();

        // Customer Profile fields
        eventData.put("customerId", "CUST-" + faker.number().digits(10));
        eventData.put("firstName", faker.name().firstName());
        eventData.put("lastName", faker.name().lastName());
        eventData.put("dateOfBirth", faker.date().birthday().toString().substring(0, 10)); // YYYY-MM-DD format
        eventData.put("gender", GENDERS[random.nextInt(GENDERS.length)]);
        eventData.put("email", faker.internet().emailAddress());
        eventData.put("phoneNumber", faker.phoneNumber().phoneNumber());
        eventData.put("address", faker.address().fullAddress());
        eventData.put("nationality", faker.nation().nationality());
        eventData.put("kycStatus", KYC_STATUSES[random.nextInt(KYC_STATUSES.length)]);
        eventData.put("riskLevel", RISK_LEVELS[random.nextInt(RISK_LEVELS.length)]);

        // Fincrime Data fields
        eventData.put("transactionId", "TXN-" + faker.number().digits(12));
        eventData.put("transactionAmount", faker.number().randomDouble(2, 10, 100000));
        eventData.put("transactionCurrency", faker.currency().code());
        eventData.put("transactionType", TRANSACTION_TYPES[random.nextInt(TRANSACTION_TYPES.length)]);
        eventData.put("suspicionScore", faker.number().randomDouble(2, 0, 100));
        eventData.put("alertGenerated", faker.bool().bool());
        eventData.put("location", faker.address().city() + ", " + faker.address().country());
        eventData.put("channel", faker.options().option("ONLINE", "MOBILE", "BRANCH", "ATM", "PHONE"));

        // Case Data fields
        eventData.put("caseId", "CASE-" + faker.number().digits(10));
        eventData.put("caseStatus", CASE_STATUSES[random.nextInt(CASE_STATUSES.length)]);
        eventData.put("caseType", CASE_TYPES[random.nextInt(CASE_TYPES.length)]);
        eventData.put("assignedTo", faker.name().fullName());
        eventData.put("priorityLevel", PRIORITY_LEVELS[random.nextInt(PRIORITY_LEVELS.length)]);

        return eventData;
    }

    /**
     * Generates random change category
     *
     * @return random change category
     */
    public String generateRandomChangeCategory() {
        return CHANGE_CATEGORIES[random.nextInt(CHANGE_CATEGORIES.length)];
    }

    /**
     * Generates random change type
     *
     * @return random change type
     */
    public String generateRandomChangeType() {
        return CHANGE_TYPES[random.nextInt(CHANGE_TYPES.length)];
    }

    /**
     * POSTs generated event data to /api/events endpoint
     *
     * @param baseUrl the base URL of the application (e.g., "http://localhost:8080")
     * @return ResponseEntity from the POST request
     */
    public ResponseEntity<?> postRandomEventToApi(String baseUrl) {
        Map<String, Object> eventData = generateRandomEventData();
        String changeCategory = generateRandomChangeCategory();
        String changeType = generateRandomChangeType();

        return postEventToApi(baseUrl, eventData, changeCategory, changeType);
    }

    /**
     * POSTs event data to /api/events endpoint
     *
     * @param baseUrl the base URL of the application
     * @param eventData the event data to post
     * @param changeCategory the change category header
     * @param changeType the change type header
     * @return ResponseEntity from the POST request
     */
    public ResponseEntity<?> postEventToApi(String baseUrl, Map<String, Object> eventData, 
                                           String changeCategory, String changeType) {
        try {
            String url = baseUrl + "/api/events";
            
            HttpHeaders headers = new HttpHeaders();
            headers.add("changeCategory", changeCategory);
            headers.add("changeType", changeType);
            headers.add("Content-Type", "application/json");

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(eventData, headers);

            log.info("Posting event to {} with changeCategory={}, changeType={}", 
                    url, changeCategory, changeType);
            log.debug("Event data: {}", eventData);

            ResponseEntity<?> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    Object.class
            );

            log.info("Response status: {}", response.getStatusCode());
            return response;
        } catch (Exception e) {
            log.error("Error posting event to API: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to post event to API", e);
        }
    }

    /**
     * POSTs multiple random events to the API
     *
     * @param baseUrl the base URL of the application
     * @param count the number of events to post
     * @return number of successful posts
     */
    public int postMultipleRandomEvents(String baseUrl, int count) {
        int successCount = 0;
        for (int i = 0; i < count; i++) {
            try {
                ResponseEntity<?> response = postRandomEventToApi(baseUrl);
                if (response.getStatusCode().is2xxSuccessful()) {
                    successCount++;
                    log.info("Successfully posted event {}/{}", i + 1, count);
                } else {
                    log.warn("Failed to post event {}/{}: {}", i + 1, count, response.getStatusCode());
                }
                // Small delay to avoid overwhelming the server
                Thread.sleep(100);
            } catch (Exception e) {
                log.error("Error posting event {}/{}: {}", i + 1, count, e.getMessage());
            }
        }
        log.info("Posted {}/{} events successfully", successCount, count);
        return successCount;
    }
}

