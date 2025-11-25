package io.sumit.mysuperapp.api;

import io.sumit.mysuperapp.avro.*;
import io.sumit.mysuperapp.service.KafkaEventProducer;
import io.sumit.mysuperapp.util.EventBuilderUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

            Metadata metadata = EventBuilderUtil.buildMetadata();
            CustomerProfile customerProfile = EventBuilderUtil.buildCustomerProfile(body);
            FincrimeData fincrimeData = EventBuilderUtil.buildFincrimeData(body);
            CaseData caseData = EventBuilderUtil.buildCaseData(body);

            Data data = EventBuilderUtil.buildData(customerProfile, fincrimeData, caseData);
            Event event = EventBuilderUtil.buildEvent(metadata, data);

            producer.send(new FcKey(UUID.randomUUID().toString()), event, changeCategory, changeType);
            return ResponseEntity.accepted().build();
        } catch (Exception e) {
            log.error("Failed to publish event: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to publish event", "message", e.getMessage()));
        }

    }
} 