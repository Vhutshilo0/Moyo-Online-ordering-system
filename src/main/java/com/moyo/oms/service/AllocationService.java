package com.moyo.oms.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.moyo.oms.domain.Inventory;
import com.moyo.oms.domain.Order;
import com.moyo.oms.domain.OrderLine;
import com.moyo.oms.domain.OutboxEvent;
import com.moyo.oms.domain.Vendor;
import com.moyo.oms.dto.OrderLineItem;
import com.moyo.oms.repo.InventoryRepo;
import com.moyo.oms.repo.OrderLineRepo;
import com.moyo.oms.repo.OrderRepo;
import com.moyo.oms.repo.OutboxEventRepo;
import com.moyo.oms.repo.VendorRepo;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.Generated;
import org.springframework.stereotype.Service;

@Service
public class AllocationService {
   private final InventoryRepo inventoryRepository;
   private final OrderRepo orderRepository;
   private final VendorRepo vendorRepository;
   private final OrderLineRepo orderLineRepo;
   private final OutboxEventRepo outboxEventRepo;
   private final ObjectMapper objectMapper;

   private String mapProductCode(String shortCode) {
      // "P1" is shorthand for "PROD-1"; codes already in full form pass through unchanged.
      if (shortCode == null || shortCode.startsWith("PROD-") || !shortCode.startsWith("P")) {
         return shortCode;
      }
      return "PROD-" + shortCode.substring(1);
   }

   public Order createAndAllocateOrder(List<OrderLineItem> items) {
      Order order = new Order();
      order.setCreatedAt(OffsetDateTime.now());
      order.setStatus("PENDING");
      order.setExternalOrderId(UUID.randomUUID().toString());
      Order savedOrder = (Order)this.orderRepository.save(order);
      List<OrderLine> orderLines = new ArrayList();

      for(OrderLineItem item : items) {
         OrderLine orderLine = new OrderLine();
         orderLine.setProductCode(item.productCode());
         orderLine.setQuantity(item.quantity());
         orderLine.setOrder(savedOrder);
         String mappedProductCode = this.mapProductCode(item.productCode());
         Optional<Inventory> inventoryOpt = this.inventoryRepository.findVendorWithAvailableProduct(mappedProductCode, item.quantity());
         if (inventoryOpt.isPresent()) {
            Inventory inventory = (Inventory)inventoryOpt.get();
            Vendor vendor = inventory.getVendor();
            orderLine.setVendor(vendor);
            orderLine.setAllocationNote("Auto-allocated to vendor: " + vendor.getName());
            inventory.setQuantity(inventory.getQuantity() - item.quantity());
            this.inventoryRepository.save(inventory);
         } else {
            orderLine.setAllocationNote("No available vendor found for product: " + item.productCode());
         }

         orderLines.add(orderLine);
      }

      this.orderLineRepo.saveAll(orderLines);
      // Add to the managed collection; replacing it breaks Hibernate's orphanRemoval tracking.
      savedOrder.getOrderLines().addAll(orderLines);

      try {
         String payload = this.objectMapper.writeValueAsString(savedOrder);
         OutboxEvent event = new OutboxEvent();
         event.setAggregateType("ORDER");
         event.setAggregateId(savedOrder.getId().toString());
         event.setEventType("ORDER_CREATED");
         event.setPayload(payload);
         event.setCreatedAt(OffsetDateTime.now());
         event.setStatus("PENDING");
         this.outboxEventRepo.save(event);
      } catch (Exception e) {
         e.printStackTrace();
      }

      return savedOrder;
   }

   @Generated
   public AllocationService(final InventoryRepo inventoryRepository, final OrderRepo orderRepository, final VendorRepo vendorRepository, final OrderLineRepo orderLineRepo, final OutboxEventRepo outboxEventRepo, final ObjectMapper objectMapper) {
      this.inventoryRepository = inventoryRepository;
      this.orderRepository = orderRepository;
      this.vendorRepository = vendorRepository;
      this.orderLineRepo = orderLineRepo;
      this.outboxEventRepo = outboxEventRepo;
      this.objectMapper = objectMapper;
   }
}
