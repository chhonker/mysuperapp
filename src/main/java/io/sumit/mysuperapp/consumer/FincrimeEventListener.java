package io.sumit.mysuperapp.consumer;

import io.sumit.mysuperapp.avro.Event;
import io.sumit.mysuperapp.avro.FcKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
public class FincrimeEventListener {

	private static final Logger log = LoggerFactory.getLogger(FincrimeEventListener.class);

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
	}
} 