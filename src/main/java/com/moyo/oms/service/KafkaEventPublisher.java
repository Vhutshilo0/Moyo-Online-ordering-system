package com.moyo.oms.service;

import java.util.concurrent.CompletableFuture;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

@Service
public class KafkaEventPublisher {
   private final KafkaTemplate<String, String> kafkaTemplate;

   public KafkaEventPublisher(final KafkaTemplate<String, String> kafkaTemplate) {
      this.kafkaTemplate = kafkaTemplate;
   }

   public void publish(String topic, String payload) {
      this.kafkaTemplate.send(topic, payload);
   }

   /**
    * Sends a keyed message. Messages with the same key go to the same partition,
    * so events for one aggregate are consumed in the order they were sent.
    */
   public CompletableFuture<SendResult<String, String>> publish(String topic, String key, String payload) {
      return this.kafkaTemplate.send(topic, key, payload);
   }
}
