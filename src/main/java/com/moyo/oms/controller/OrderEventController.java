package com.moyo.oms.controller;

import com.moyo.oms.domain.Order;
import com.moyo.oms.dto.OrderLineItem;
import com.moyo.oms.service.AllocationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/order-events"})
public class OrderEventController {
   private final AllocationService allocationService;

   public OrderEventController(AllocationService allocationService) {
      this.allocationService = allocationService;
   }

   @PostMapping
   public ResponseEntity<Order> createOrder(@RequestBody com.moyo.oms.dto.@Valid OrderCreatedEvent event) {
      List<OrderLineItem> items = event.items().stream().map((i) -> new OrderLineItem(i.productCode(), i.quantity())).toList();
      Order created = this.allocationService.createAndAllocateOrder(items);
      return ResponseEntity.ok(created);
   }
}
