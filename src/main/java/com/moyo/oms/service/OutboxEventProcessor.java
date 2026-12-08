package com.moyo.oms.service;

import com.moyo.oms.repo.OutboxEventRepo;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class OutboxEventProcessor {
   @Generated
   private static final Logger log = LoggerFactory.getLogger(OutboxEventProcessor.class);
   private final OutboxEventRepo outboxEventRepo;
   private static final String TOPIC = "order-events";

   public void processPendingEvents() {
   }

   @Generated
   public OutboxEventProcessor(final OutboxEventRepo outboxEventRepo) {
      this.outboxEventRepo = outboxEventRepo;
   }
}
