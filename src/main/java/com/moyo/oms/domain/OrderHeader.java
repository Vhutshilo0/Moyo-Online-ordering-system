package com.moyo.oms.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.Generated;

@Entity
@Table(
   name = "orders"
)
public class OrderHeader {
   @Id
   @GeneratedValue(
      strategy = GenerationType.IDENTITY
   )
   private Long id;
   @Column(
      nullable = false,
      unique = true
   )
   private String externalOrderId;
   @Column(
      nullable = false
   )
   private String status;
   private OffsetDateTime createdAt;

   @Generated
   public static OrderHeaderBuilder builder() {
      return new OrderHeaderBuilder();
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
   public OrderHeader() {
   }

   @Generated
   public OrderHeader(final Long id, final String externalOrderId, final String status, final OffsetDateTime createdAt) {
      this.id = id;
      this.externalOrderId = externalOrderId;
      this.status = status;
      this.createdAt = createdAt;
   }

   @Generated
   public static class OrderHeaderBuilder {
      @Generated
      private Long id;
      @Generated
      private String externalOrderId;
      @Generated
      private String status;
      @Generated
      private OffsetDateTime createdAt;

      @Generated
      OrderHeaderBuilder() {
      }

      @Generated
      public OrderHeaderBuilder id(final Long id) {
         this.id = id;
         return this;
      }

      @Generated
      public OrderHeaderBuilder externalOrderId(final String externalOrderId) {
         this.externalOrderId = externalOrderId;
         return this;
      }

      @Generated
      public OrderHeaderBuilder status(final String status) {
         this.status = status;
         return this;
      }

      @Generated
      public OrderHeaderBuilder createdAt(final OffsetDateTime createdAt) {
         this.createdAt = createdAt;
         return this;
      }

      @Generated
      public OrderHeader build() {
         return new OrderHeader(this.id, this.externalOrderId, this.status, this.createdAt);
      }

      @Generated
      public String toString() {
         String var10000 = String.valueOf(this.id);
         return "OrderHeader.OrderHeaderBuilder(id=" + var10000 + ", externalOrderId=" + this.externalOrderId + ", status=" + this.status + ", createdAt=" + String.valueOf(this.createdAt) + ")";
      }
   }
}
