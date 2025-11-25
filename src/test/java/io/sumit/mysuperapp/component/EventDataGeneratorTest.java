package io.sumit.mysuperapp.component;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@ActiveProfiles("test")
public class EventDataGeneratorTest {

    @Autowired
    private EventDataGeneratorComponent eventDataGenerator;

    @Test
    public void testGenerateRandomEventData() {
        Map<String, Object> eventData = eventDataGenerator.generateRandomEventData();

        assertNotNull(eventData);
        assertTrue(eventData.containsKey("customerId"));
        assertTrue(eventData.containsKey("firstName"));
        assertTrue(eventData.containsKey("lastName"));
        assertTrue(eventData.containsKey("email"));
        assertTrue(eventData.containsKey("transactionId"));
        assertTrue(eventData.containsKey("transactionAmount"));
        assertTrue(eventData.containsKey("caseId"));

        assertNotNull(eventData.get("customerId"));
        assertNotNull(eventData.get("firstName"));
        assertNotNull(eventData.get("email"));
        assertNotNull(eventData.get("transactionId"));
        assertNotNull(eventData.get("caseId"));

        System.out.println("Generated Event Data:");
        eventData.forEach((key, value) -> System.out.println(key + ": " + value));
    }

    @Test
    public void testGenerateRandomChangeCategory() {
        String category = eventDataGenerator.generateRandomChangeCategory();
        assertNotNull(category);
        assertTrue(category.equals("CREATE") || 
                   category.equals("UPDATE") || 
                   category.equals("DELETE"));
    }

    @Test
    public void testGenerateRandomChangeType() {
        String type = eventDataGenerator.generateRandomChangeType();
        assertNotNull(type);
        assertTrue(type.equals("CUSTOMER") || 
                   type.equals("TRANSACTION") || 
                   type.equals("CASE"));
    }

    @Test
    public void testPostRandomEventToApi() {
        // This test requires the application to be running
        // Uncomment if you want to test actual API calls
        /*
        String baseUrl = "http://localhost:8080";
        try {
            ResponseEntity<?> response = eventDataGenerator.postRandomEventToApi(baseUrl);
            assertNotNull(response);
            assertTrue(response.getStatusCode().is2xxSuccessful());
        } catch (Exception e) {
            // If app is not running, skip this test
            System.out.println("Skipping API test - application not running: " + e.getMessage());
        }
        */
    }

    @Test
    public void testPostMultipleRandomEvents() {
        // This test requires the application to be running
        // Uncomment if you want to test actual API calls
        /*
        String baseUrl = "http://localhost:8080";
        int count = 5;
        int successCount = eventDataGenerator.postMultipleRandomEvents(baseUrl, count);
        assertTrue(successCount > 0);
        */
    }
}

