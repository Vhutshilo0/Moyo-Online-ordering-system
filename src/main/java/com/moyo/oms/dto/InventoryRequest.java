package com.moyo.oms.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record InventoryRequest(@NotBlank String productCode, @Min(0L) int quantity) {
}
