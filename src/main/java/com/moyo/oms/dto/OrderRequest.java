package com.moyo.oms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;
import java.util.List;

public record OrderRequest(@NotBlank String externalOrderId, @NotBlank String status, @NotNull OffsetDateTime createdAt, @NotEmpty List<OrderLineItem> orderLines) {
}
