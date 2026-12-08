package com.moyo.oms.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.OffsetDateTime;
import lombok.Generated;

@Entity
public class OutboxEvent {
   @Id
   @GeneratedValue(
      strategy = GenerationType.IDENTITY
   )
   private Long id;
   @Column(
      nullable = false
   )
   private String aggregateType;
   @Column(
      nullable = false
   )
   private String aggregateId;
   @Column(
      nullable = false
   )
   private String eventType;
   @Column(
      nullable = false,
      columnDefinition = "text"
   )
   private String payload;
   @Column(
      nullable = false
   )
   private String status;
   private OffsetDateTime createdAt;

   @Generated
   public static OutboxEventBuilder builder() {
      return new OutboxEventBuilder();
   }

   @Generated
   public Long getId() {
      return this.id;
   }

   @Generated
   public String getAggregateType() {
      return this.aggregateType;
   }

   @Generated
   public String getAggregateId() {
      return this.aggregateId;
   }

   @Generated
   public String getEventType() {
      return this.eventType;
   }

   @Generated
   public String getPayload() {
      return this.payload;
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
   public void setAggregateType(final String aggregateType) {
      this.aggregateType = aggregateType;
   }

   @Generated
   public void setAggregateId(final String aggregateId) {
      this.aggregateId = aggregateId;
   }

   @Generated
   public void setEventType(final String eventType) {
      this.eventType = eventType;
   }

   @Generated
   public void setPayload(final String payload) {
      this.payload = payload;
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
   public OutboxEvent() {
   }

   @Generated
   public OutboxEvent(final Long id, final String aggregateType, final String aggregateId, final String eventType, final String payload, final String status, final OffsetDateTime createdAt) {
      this.id = id;
      this.aggregateType = aggregateType;
      this.aggregateId = aggregateId;
      this.eventType = eventType;
      this.payload = payload;
      this.status = status;
      this.createdAt = createdAt;
   }

   @Generated
   public static class OutboxEventBuilder {
      @Generated
      private Long id;
      @Generated
      private String aggregateType;
      @Generated
      private String aggregateId;
      @Generated
      private String eventType;
      @Generated
      private String payload;
      @Generated
      private String status;
      @Generated
      private OffsetDateTime createdAt;

      @Generated
      OutboxEventBuilder() {
      }

      @Generated
      public OutboxEventBuilder id(final Long id) {
         this.id = id;
         return this;
      }

      @Generated
      public OutboxEventBuilder aggregateType(final String aggregateType) {
         this.aggregateType = aggregateType;
         return this;
      }

      @Generated
      public OutboxEventBuilder aggregateId(final String aggregateId) {
         this.aggregateId = aggregateId;
         return this;
      }

      @Generated
      public OutboxEventBuilder eventType(final String eventType) {
         this.eventType = eventType;
         return this;
      }

      @Generated
      public OutboxEventBuilder payload(final String payload) {
         this.payload = payload;
         return this;
      }

      @Generated
      public OutboxEventBuilder status(final String status) {
         this.status = status;
         return this;
      }

      @Generated
      public OutboxEventBuilder createdAt(final OffsetDateTime createdAt) {
         this.createdAt = createdAt;
         return this;
      }

      @Generated
      public OutboxEvent build() {
         return new OutboxEvent(this.id, this.aggregateType, this.aggregateId, this.eventType, this.payload, this.status, this.createdAt);
      }

      @Generated
      public String toString() {
         String var10000 = String.valueOf(this.id);
         return "OutboxEvent.OutboxEventBuilder(id=" + var10000 + ", aggregateType=" + this.aggregateType + ", aggregateId=" + this.aggregateId + ", eventType=" + this.eventType + ", payload=" + this.payload + ", status=" + this.status + ", createdAt=" + String.valueOf(this.createdAt) + ")";
      }
   }
}
