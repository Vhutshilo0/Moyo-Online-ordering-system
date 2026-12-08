package com.moyo.oms.domain;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Generated;

@Entity
@Table(
   name = "order_line"
)
public class OrderLine {
   @Id
   @GeneratedValue(
      strategy = GenerationType.IDENTITY
   )
   private Long id;
   @ManyToOne
   @JoinColumn(
      name = "order_id",
      nullable = false
   )
   @JsonBackReference
   private Order order;
   @Column(
      name = "product_code",
      nullable = false
   )
   private String productCode;
   @Column(
      nullable = false
   )
   private Integer quantity;
   @ManyToOne(
      fetch = FetchType.LAZY,
      optional = true
   )
   @JoinColumn(
      name = "vendor_id",
      foreignKey = @ForeignKey(
   name = "fk_orderline_vendor"
)
   )
   private Vendor vendor;
   @Column(
      name = "allocation_note"
   )
   private String allocationNote;

   @Generated
   public static OrderLineBuilder builder() {
      return new OrderLineBuilder();
   }

   @Generated
   public Long getId() {
      return this.id;
   }

   @Generated
   public Order getOrder() {
      return this.order;
   }

   @Generated
   public String getProductCode() {
      return this.productCode;
   }

   @Generated
   public Integer getQuantity() {
      return this.quantity;
   }

   @Generated
   public Vendor getVendor() {
      return this.vendor;
   }

   @Generated
   public String getAllocationNote() {
      return this.allocationNote;
   }

   @Generated
   public void setId(final Long id) {
      this.id = id;
   }

   @Generated
   public void setOrder(final Order order) {
      this.order = order;
   }

   @Generated
   public void setProductCode(final String productCode) {
      this.productCode = productCode;
   }

   @Generated
   public void setQuantity(final Integer quantity) {
      this.quantity = quantity;
   }

   @Generated
   public void setVendor(final Vendor vendor) {
      this.vendor = vendor;
   }

   @Generated
   public void setAllocationNote(final String allocationNote) {
      this.allocationNote = allocationNote;
   }

   @Generated
   public OrderLine() {
   }

   @Generated
   public OrderLine(final Long id, final Order order, final String productCode, final Integer quantity, final Vendor vendor, final String allocationNote) {
      this.id = id;
      this.order = order;
      this.productCode = productCode;
      this.quantity = quantity;
      this.vendor = vendor;
      this.allocationNote = allocationNote;
   }

   @Generated
   public static class OrderLineBuilder {
      @Generated
      private Long id;
      @Generated
      private Order order;
      @Generated
      private String productCode;
      @Generated
      private Integer quantity;
      @Generated
      private Vendor vendor;
      @Generated
      private String allocationNote;

      @Generated
      OrderLineBuilder() {
      }

      @Generated
      public OrderLineBuilder id(final Long id) {
         this.id = id;
         return this;
      }

      @Generated
      public OrderLineBuilder order(final Order order) {
         this.order = order;
         return this;
      }

      @Generated
      public OrderLineBuilder productCode(final String productCode) {
         this.productCode = productCode;
         return this;
      }

      @Generated
      public OrderLineBuilder quantity(final Integer quantity) {
         this.quantity = quantity;
         return this;
      }

      @Generated
      public OrderLineBuilder vendor(final Vendor vendor) {
         this.vendor = vendor;
         return this;
      }

      @Generated
      public OrderLineBuilder allocationNote(final String allocationNote) {
         this.allocationNote = allocationNote;
         return this;
      }

      @Generated
      public OrderLine build() {
         return new OrderLine(this.id, this.order, this.productCode, this.quantity, this.vendor, this.allocationNote);
      }

      @Generated
      public String toString() {
         String var10000 = String.valueOf(this.id);
         return "OrderLine.OrderLineBuilder(id=" + var10000 + ", order=" + String.valueOf(this.order) + ", productCode=" + this.productCode + ", quantity=" + String.valueOf(this.quantity) + ", vendor=" + String.valueOf(this.vendor) + ", allocationNote=" + this.allocationNote + ")";
      }
   }
}
