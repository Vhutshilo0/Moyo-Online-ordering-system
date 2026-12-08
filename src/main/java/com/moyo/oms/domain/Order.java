package com.moyo.oms.domain;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;

@Entity
@Table(
   name = "orders"
)
public class Order {
   @Id
   @GeneratedValue(
      strategy = GenerationType.IDENTITY
   )
   private Long id;
   private String externalOrderId;
   @Column(
      nullable = false
   )
   private String status;
   @Column(
      nullable = false
   )
   private OffsetDateTime createdAt;
   @OneToMany(
      mappedBy = "order",
      cascade = {CascadeType.ALL},
      orphanRemoval = true
   )
   @JsonManagedReference
   private List<OrderLine> orderLines;

   public void addOrderLine(OrderLine line) {
      this.orderLines.add(line);
      line.setOrder(this);
   }

   public void removeOrderLine(OrderLine line) {
      this.orderLines.remove(line);
      line.setOrder((Order)null);
   }

   @Generated
   private static List<OrderLine> $default$orderLines() {
      return new ArrayList();
   }

   @Generated
   public static OrderBuilder builder() {
      return new OrderBuilder();
   }

   @Generated
   public Long getId() {
      return this.id;
   }

   @Generated
   public String getExternalOrderId() {
      return this.externalOrderId;
   }

   @Generated
   public String getStatus() {
      return this.status;
   }

   @Generated
   public OffsetDateTime getCreatedAt() {
      return this.createdAt;
   }

   @Generated
   public List<OrderLine> getOrderLines() {
      return this.orderLines;
   }

   @Generated
   public void setId(final Long id) {
      this.id = id;
   }

   @Generated
   public void setExternalOrderId(final String externalOrderId) {
      this.externalOrderId = externalOrderId;
   }

   @Generated
   public void setStatus(final String status) {
      this.status = status;
   }

   @Generated
   public void setCreatedAt(final OffsetDateTime createdAt) {
      this.createdAt = createdAt;
   }

   @Generated
   public void setOrderLines(final List<OrderLine> orderLines) {
      this.orderLines = orderLines;
   }

   @Generated
   public Order() {
      this.orderLines = $default$orderLines();
   }

   @Generated
   public Order(final Long id, final String externalOrderId, final String status, final OffsetDateTime createdAt, final List<OrderLine> orderLines) {
      this.id = id;
      this.externalOrderId = externalOrderId;
      this.status = status;
      this.createdAt = createdAt;
      this.orderLines = orderLines;
   }

   @Generated
   public static class OrderBuilder {
      @Generated
      private Long id;
      @Generated
      private String externalOrderId;
      @Generated
      private String status;
      @Generated
      private OffsetDateTime createdAt;
      @Generated
      private List<OrderLine> orderLines$value;
      @Generated
      private boolean orderLines$set;

      @Generated
      OrderBuilder() {
      }

      @Generated
      public OrderBuilder id(final Long id) {
         this.id = id;
         return this;
      }

      @Generated
      public OrderBuilder externalOrderId(final String externalOrderId) {
         this.externalOrderId = externalOrderId;
         return this;
      }

      @Generated
      public OrderBuilder status(final String status) {
         this.status = status;
         return this;
      }

      @Generated
      public OrderBuilder createdAt(final OffsetDateTime createdAt) {
         this.createdAt = createdAt;
         return this;
      }

      @Generated
      public OrderBuilder orderLines(final List<OrderLine> orderLines) {
         this.orderLines$value = orderLines;
         this.orderLines$set = true;
         return this;
      }

      @Generated
      public Order build() {
         List<OrderLine> orderLines$value = this.orderLines$value;
         if (!this.orderLines$set) {
            orderLines$value = Order.$default$orderLines();
         }

         return new Order(this.id, this.externalOrderId, this.status, this.createdAt, orderLines$value);
      }

      @Generated
      public String toString() {
         String var10000 = String.valueOf(this.id);
         return "Order.OrderBuilder(id=" + var10000 + ", externalOrderId=" + this.externalOrderId + ", status=" + this.status + ", createdAt=" + String.valueOf(this.createdAt) + ", orderLines$value=" + String.valueOf(this.orderLines$value) + ")";
      }
   }
}
