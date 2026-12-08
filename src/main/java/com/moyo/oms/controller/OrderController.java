package com.moyo.oms.controller;

import com.moyo.oms.domain.Order;
import com.moyo.oms.domain.OrderLine;
import com.moyo.oms.dto.OrderLineItem;
import com.moyo.oms.dto.OrderRequest;
import com.moyo.oms.repo.OrderRepo;
import lombok.Generated;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/orders"})
public class OrderController {
   private final OrderRepo orderRepo;

   @PostMapping
   public ResponseEntity<Order> createOrder(@RequestBody OrderRequest request) {
      Order order = Order.builder().externalOrderId(request.externalOrderId()).status(request.status()).createdAt(request.createdAt()).build();

      for(OrderLineItem item : request.orderLines()) {
         OrderLine line = OrderLine.builder().productCode(item.productCode()).quantity(item.quantity()).build();
         order.addOrderLine(line);
      }

      Order saved = (Order)this.orderRepo.save(order);
      return ResponseEntity.ok(saved);
   }

   @Generated
   public OrderController(final OrderRepo orderRepo) {
      this.orderRepo = orderRepo;
   }
}
