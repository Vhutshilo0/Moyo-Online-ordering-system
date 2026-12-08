package com.moyo.oms.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public class OrderCreatedEvent {
   private @NotEmpty String externalOrderId;
   private @NotEmpty List<OrderLineItem> items;

   public String externalOrderId() {
      return this.externalOrderId;
   }

   public List<OrderLineItem> items() {
      return this.items;
   }

   public void setExternalOrderId(String externalOrderId) {
      this.externalOrderId = externalOrderId;
   }

   public void setItems(List<OrderLineItem> items) {
      this.items = items;
   }

   public com.moyo.oms.dto.OrderLineItem[] getItems() {
      throw new UnsupportedOperationException("Unimplemented method 'getItems'");
   }

   public static class OrderLineItem {
      private @NotEmpty String productCode;
      private @NotNull Integer quantity;

      public String productCode() {
         return this.productCode;
      }

      public Integer quantity() {
         return this.quantity;
      }

      public void setProductCode(String productCode) {
         this.productCode = productCode;
      }

      public void setQuantity(Integer quantity) {
         this.quantity = quantity;
      }
   }
}
