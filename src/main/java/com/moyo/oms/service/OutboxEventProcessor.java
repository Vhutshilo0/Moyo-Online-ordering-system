package com.moyo.oms.service;

import com.moyo.oms.domain.OutboxEvent;
import com.moyo.oms.repo.OutboxEventRepo;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Relays outbox events to Kafka.
 *
 * Every poll it takes the oldest PENDING events, sends each one keyed by its
 * aggregate id, waits for the broker to acknowledge it and only then marks it
 * SENT. If a send fails the batch stops, so later events never overtake an
 * earlier one, and the failed event is retried on the next poll. Delivery is
 * therefore at least once: consumers should tolerate the odd duplicate.
 */
@Component
public class OutboxEventProcessor {
   private static final Logger log = LoggerFactory.getLogger(OutboxEventProcessor.class);

   static final String STATUS_PENDING = "PENDING";
   static final String STATUS_SENT = "SENT";

   private final OutboxEventRepo outboxEventRepo;
   private final KafkaEventPublisher publisher;
   private final String topic;
   private final long sendTimeoutMs;

   public OutboxEventProcessor(
         final OutboxEventRepo outboxEventRepo,
         final KafkaEventPublisher publisher,
         @Value("${oms.outbox.topic:order-events}") final String topic,
         @Value("${oms.outbox.send-timeout-ms:20000}") final long sendTimeoutMs) {
      this.outboxEventRepo = outboxEventRepo;
      this.publisher = publisher;
      this.topic = topic;
      this.sendTimeoutMs = sendTimeoutMs;
   }

   @Scheduled(
      initialDelayString = "${oms.outbox.initial-delay-ms:5000}",
      fixedDelayString = "${oms.outbox.poll-interval-ms:5000}"
   )
   public void processPendingEvents() {
      List<OutboxEvent> pending = this.outboxEventRepo.findTop50ByStatusOrderByCreatedAtAsc(STATUS_PENDING);
      if (pending.isEmpty()) {
         return;
      }

      int sent = 0;
      for (OutboxEvent event : pending) {
         try {
            this.publisher.publish(this.topic, event.getAggregateId(), event.getPayload())
               .get(this.sendTimeoutMs, TimeUnit.MILLISECONDS);
         } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Interrupted while publishing outbox event {}; will retry", event.getId());
            break;
         } catch (Exception e) {
            log.warn("Could not publish outbox event {} to '{}'; will retry next poll: {}",
               event.getId(), this.topic, e.getMessage());
            break;
         }

         event.setStatus(STATUS_SENT);
         this.outboxEventRepo.save(event);
         sent++;
      }

      log.info("Published {} of {} pending outbox event(s) to '{}'", sent, pending.size(), this.topic);
   }
}
