package com.moyo.oms.service;

import lombok.Generated;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaEventPublisher {
   private final KafkaTemplate<String, String> kafkaTemplate;

   public void publish(String topic, String payload) {
      this.kafkaTemplate.send(topic, payload);
   }

   @Generated
   public KafkaEventPublisher(final KafkaTemplate<String, String> kafkaTemplate) {
      this.kafkaTemplate = kafkaTemplate;
   }
}
