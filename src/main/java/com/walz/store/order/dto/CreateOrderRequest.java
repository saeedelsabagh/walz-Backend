package com.walz.store.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public record CreateOrderRequest(
        @NotBlank String customerName, @NotBlank @Pattern(regexp = "^[0-9+\\s-]{8,20}$") String phone,
        @NotBlank String governorate, @NotBlank String city, @NotBlank String address, String notes,
        @NotEmpty List<@Valid Item> items
) {
    public record Item(@NotNull Long productId, @Min(1) @Max(20) int quantity, @NotBlank String size,
                       @NotBlank String color) {
    }
}
