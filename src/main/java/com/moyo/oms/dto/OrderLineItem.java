package com.moyo.oms.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record OrderLineItem(@NotBlank String productCode, @Min(1L) int quantity) {
}
