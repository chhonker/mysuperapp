package io.sumit.mysuperapp.integration;

import io.sumit.mysuperapp.component.EventDataGeneratorComponent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test that POSTs random event data to the /api/events endpoint.
 * 
 * Run this test while the application is running to test the actual API.
 * Or run it with @SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
 * to start an embedded server.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class EventDataPosterIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private EventDataGeneratorComponent eventDataGenerator;

    @Test
    public void testPostSingleRandomEvent() {
        String baseUrl = "http://localhost:" + port;
        
        ResponseEntity<?> response = eventDataGenerator.postRandomEventToApi(baseUrl);
        
        assertNotNull(response);
        assertTrue(response.getStatusCode().is2xxSuccessful(), 
                   "Expected 2xx status, got: " + response.getStatusCode());
        
        System.out.println("Successfully posted event. Status: " + response.getStatusCode());
    }

    @Test
    public void testPostMultipleRandomEvents() {
        String baseUrl = "http://localhost:" + port;
        int count = 10;
        
        int successCount = eventDataGenerator.postMultipleRandomEvents(baseUrl, count);
        
        assertTrue(successCount > 0, "Expected at least one successful post");
        System.out.println("Posted " + successCount + "/" + count + " events successfully");
    }
}

