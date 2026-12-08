package com.moyo.oms.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Generated;

@Entity
@Table(
   name = "inventory",
   uniqueConstraints = {@UniqueConstraint(
   name = "uq_inv",
   columnNames = {"vendor_id", "product_code"}
)}
)
public class Inventory {
   @Id
   @GeneratedValue(
      strategy = GenerationType.IDENTITY
   )
   private Long id;
   @ManyToOne(
      fetch = FetchType.LAZY
   )
   @JoinColumn(
      name = "vendor_id",
      nullable = false
   )
   private Vendor vendor;
   @Column(
      name = "product_code",
      nullable = false
   )
   private String productCode;
   @Column(
      nullable = false
   )
   private int quantity;

   @Generated
   public Long getId() {
      return this.id;
   }

   @Generated
   public Vendor getVendor() {
      return this.vendor;
   }

   @Generated
   public String getProductCode() {
      return this.productCode;
   }

   @Generated
   public int getQuantity() {
      return this.quantity;
   }

   @Generated
   public void setId(final Long id) {
      this.id = id;
   }

   @Generated
   public void setVendor(final Vendor vendor) {
      this.vendor = vendor;
   }

   @Generated
   public void setProductCode(final String productCode) {
      this.productCode = productCode;
   }

   @Generated
   public void setQuantity(final int quantity) {
      this.quantity = quantity;
   }
}
