package com.moyo.oms.controller;

import com.moyo.oms.repo.OutboxEventRepo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/outbox"})
public class OutboxController {
   private final OutboxEventRepo outboxEventRepo;

   public OutboxController(OutboxEventRepo outboxEventRepo) {
      this.outboxEventRepo = outboxEventRepo;
   }

   @GetMapping({"/pending"})
   public Object pending() {
      return this.outboxEventRepo.findTop50ByStatusOrderByCreatedAtAsc("PENDING");
   }
}
