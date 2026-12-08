package com.moyo.oms.dto;

import jakarta.validation.constraints.NotBlank;

public record VendorRequest(@NotBlank String name) {
}
