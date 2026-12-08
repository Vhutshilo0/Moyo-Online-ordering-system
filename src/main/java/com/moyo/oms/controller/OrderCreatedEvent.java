package com.moyo.oms.controller;

import com.moyo.oms.dto.OrderLineItem;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;
import java.util.List;

public record OrderCreatedEvent(@NotBlank String externalOrderId, @NotNull OffsetDateTime createdAt, @NotEmpty List<OrderLineItem> items) {
}
