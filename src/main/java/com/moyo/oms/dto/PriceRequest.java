package com.moyo.oms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record PriceRequest(@NotBlank String productCode, @NotNull BigDecimal unitPrice, @NotBlank String currency) {
}
