package io.sumit.mysuperapp.config;

import io.sumit.mysuperapp.avro.Event;
import io.sumit.mysuperapp.avro.FcKey;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

import java.util.HashMap;
import java.util.Map;

@EnableKafka
@Configuration
public class KafkaConfig {

	@Value("${spring.kafka.bootstrap-servers}")
	private String bootstrapServers;

	@Value("${app.kafka.topic}")
	private String topicName;

	@Bean
	public NewTopic fincrimeTopic() {
		return TopicBuilder.name(topicName).partitions(3).replicas(1).build();
	}

	@Bean
	public ProducerFactory<FcKey, Event> producerFactory(@Value("${spring.kafka.properties.schema.registry.url}") String schemaRegistryUrl) {
		Map<String, Object> props = new HashMap<>();
		props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
		props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, io.confluent.kafka.serializers.KafkaAvroSerializer.class);
		props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, io.confluent.kafka.serializers.KafkaAvroSerializer.class);
		props.put("schema.registry.url", schemaRegistryUrl);
		props.put("auto.register.schemas", true);
		props.put("use.latest.version", true);
		return new DefaultKafkaProducerFactory<>(props);
	}

	@Bean
	public KafkaTemplate<FcKey, Event> kafkaTemplate(ProducerFactory<FcKey, Event> producerFactory) {
		return new KafkaTemplate<>(producerFactory);
	}

	@Bean
	public DefaultKafkaConsumerFactory<FcKey, Event> consumerFactory(
			@Value("${spring.kafka.properties.schema.registry.url}") String schemaRegistryUrl,
			@Value("${spring.kafka.consumer.group-id}") String groupId) {
		Map<String, Object> props = new HashMap<>();
		props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
		props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
		props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, io.confluent.kafka.serializers.KafkaAvroDeserializer.class);
		props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, io.confluent.kafka.serializers.KafkaAvroDeserializer.class);
		props.put("schema.registry.url", schemaRegistryUrl);
		props.put("specific.avro.reader", true);
		return new DefaultKafkaConsumerFactory<>(props);
	}

	@Bean
	public ConcurrentKafkaListenerContainerFactory<FcKey, Event> kafkaListenerContainerFactory(
			DefaultKafkaConsumerFactory<FcKey, Event> consumerFactory) {
		ConcurrentKafkaListenerContainerFactory<FcKey, Event> factory = new ConcurrentKafkaListenerContainerFactory<>();
		factory.setConsumerFactory(consumerFactory);
		return factory;
	}
} 