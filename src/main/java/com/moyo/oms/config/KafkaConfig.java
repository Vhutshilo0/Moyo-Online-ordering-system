package com.moyo.oms.config;

import java.util.HashMap;
import java.util.Map;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

@Configuration
public class KafkaConfig {
   @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
   private String bootstrapServers;

   @Bean
   public ProducerFactory<String, String> producerFactory() {
      Map<String, Object> config = new HashMap<>();
      config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, this.bootstrapServers);
      config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
      config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
      // Only count a send as done once all in-sync replicas have it, without duplicating on retry.
      config.put(ProducerConfig.ACKS_CONFIG, "all");
      config.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
      // Give up quickly when the broker is unreachable so the outbox poller can retry later.
      config.put(ProducerConfig.MAX_BLOCK_MS_CONFIG, 10000);
      config.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, 10000);
      config.put(ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, 15000);
      return new DefaultKafkaProducerFactory<>(config);
   }

   @Bean
   public KafkaTemplate<String, String> kafkaTemplate() {
      return new KafkaTemplate<>(this.producerFactory());
   }
}
