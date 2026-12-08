package com.moyo.oms.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import lombok.Generated;

@Entity
@Table(
   name = "price",
   uniqueConstraints = {@UniqueConstraint(
   columnNames = {"vendor_id", "product_code"}
)}
)
public class Price {
   @Id
   @GeneratedValue(
      strategy = GenerationType.IDENTITY
   )
   private Long id;
   @ManyToOne(
      optional = false
   )
   @JoinColumn(
      name = "vendor_id"
   )
   private Vendor vendor;
   @Column(
      name = "product_code",
      nullable = false
   )
   private String productCode;
   @Column(
      name = "unit_price",
      nullable = false
   )
   private BigDecimal unitPrice;
   @Column(
      nullable = false,
      length = 8
   )
   private String currency;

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
   public BigDecimal getUnitPrice() {
      return this.unitPrice;
   }

   @Generated
   public String getCurrency() {
      return this.currency;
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
   public void setUnitPrice(final BigDecimal unitPrice) {
      this.unitPrice = unitPrice;
   }

   @Generated
   public void setCurrency(final String currency) {
      this.currency = currency;
   }
}
