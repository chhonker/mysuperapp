package io.sumit.mysuperapp.consumer;

import io.sumit.mysuperapp.avro.FcKey;
import io.sumit.mysuperapp.service.EventPersistenceService;
import io.sumit.mysuperapp.service.PrototypePrinter;
import io.sumit.mysuperapp.service.SingletonPrinter;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FincrimeEventListener {

    private static final Logger log = LoggerFactory.getLogger(FincrimeEventListener.class);

    private final ObjectProvider<PrototypePrinter> prototypePrinterObjectProvider;
    private final SingletonPrinter singletonPrinter;
    private final EventPersistenceService eventPersistenceService;

    @KafkaListener(topics = "${app.kafka.topic}", containerFactory = "kafkaListenerContainerFactory")
    public void onMessage(io.sumit.mysuperapp.avro.Event event,
                          @Header(name = KafkaHeaders.RECEIVED_KEY, required = false) FcKey key,
                          @Header(name = "changeCategory", required = false) String changeCategory,
                          @Header(name = "changeType", required = false) String changeType) {
        log.info("Consumed Event id={} key={} changeCategory={} changeType={} type={} amount={}",
                event.getMetadata().getId(),
                key,
                changeCategory,
                changeType,
                event.getData().getFincrimeData().getTransactionType(),
                event.getData().getFincrimeData().getTransactionAmount());

        // Save event to database
        try {
            String fcKey = key != null ? key.getKey().toString() : null;
            eventPersistenceService.saveEvent(event, fcKey, changeCategory, changeType);
            log.info("Successfully saved event to database: {}", event.getMetadata().getId());
        } catch (Exception e) {
            log.error("Failed to save event to database: {}", e.getMessage(), e);
        }

        // calling prototype printer
        prototypePrinterObjectProvider.getObject().print();
        singletonPrinter.print();
    }
} 