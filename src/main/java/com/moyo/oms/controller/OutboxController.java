package com.moyo.oms.controller;

import com.moyo.oms.domain.OutboxEvent;
import com.moyo.oms.repo.OutboxEventRepo;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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

   /** The 100 most recent events, whatever their status. */
   @GetMapping
   public List<OutboxEvent> recent() {
      return this.outboxEventRepo
         .findAll(PageRequest.of(0, 100, Sort.by(Sort.Direction.DESC, "createdAt")))
         .getContent();
   }

   @GetMapping({"/pending"})
   public Object pending() {
      return this.outboxEventRepo.findTop50ByStatusOrderByCreatedAtAsc("PENDING");
   }
}
