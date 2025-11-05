
package io.sumit.mysuperapp.service;

import io.sumit.mysuperapp.avro.Event;
import io.sumit.mysuperapp.avro.FcKey;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class KafkaEventProducer {

    private final KafkaTemplate<FcKey, Event> kafkaTemplate;
    private final String topic;
    private final long sendTimeoutMs;

    public KafkaEventProducer(KafkaTemplate<FcKey, Event> kafkaTemplate,
                              @Value("${app.kafka.topic}") String topic,
                              @Value("${app.kafka.send.timeout.ms:5000}") long sendTimeoutMs) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
        this.sendTimeoutMs = sendTimeoutMs;
    }

    public void send(FcKey key, Event event, String changeCategory, String changeType) {
        try {
            if (key == null) {
                throw new IllegalArgumentException("Key cannot be null");
            }
            if (event == null) {
                throw new IllegalArgumentException("Event cannot be null");
            }

            ProducerRecord<FcKey, Event> record = new ProducerRecord<>(topic, key, event);
            record.headers().add(new RecordHeader("changeCategory", changeCategory.getBytes(StandardCharsets.UTF_8)));
            record.headers().add(new RecordHeader("changeType", changeType.getBytes(StandardCharsets.UTF_8)));

            CompletableFuture<SendResult<FcKey, Event>> future = kafkaTemplate.send(record);

            // Add success and failure callbacks
            future.whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error("Failed to send event to topic {}: {}", topic, ex.getMessage(), ex);
                    handleSendFailure(key, event, changeCategory, changeType, ex);
                } else {
                    log.debug("Successfully sent event to topic {} with offset {}",
                            topic, result.getRecordMetadata().offset());
                }
            });

            // Wait for completion with timeout
            future.get(sendTimeoutMs, TimeUnit.MILLISECONDS);

        } catch (org.apache.kafka.common.errors.SerializationException e) {
            log.error("Avro serialization failed. Check Schema Registry configuration and schema compatibility. Error: {}", e.getMessage());
            throw new RuntimeException("Avro serialization error - check Schema Registry setup", e);
        } catch (Exception e) {
            log.error("Error sending event to Kafka: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to send event to Kafka", e);
        }
    }

    private void handleSendFailure(FcKey key, Event event, String changeCategory,
                                   String changeType, Throwable ex) {
        // Log the failure for monitoring/alerting
        log.error("Event send failed - Key: {}, ChangeCategory: {}, ChangeType: {}, Error: {}",
                key, changeCategory, changeType, ex.getMessage());

        // Specific handling for serialization errors
        if (ex instanceof org.apache.kafka.common.errors.SerializationException) {
            log.error("Serialization error detected. Please verify:");
            log.error("1. Schema Registry is accessible");
            log.error("2. Schemas are properly registered");
            log.error("3. Avro objects match registered schemas");

            // Here you could implement:
            // - Dead letter queue
            // - Retry mechanism
            // - Fallback storage (database, file, etc.)
        }
    }
}