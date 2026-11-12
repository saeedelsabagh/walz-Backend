package com.walz.store.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateOrderRequest(
 @NotBlank @Size(max=120) String customerName,
 @NotBlank @Pattern(regexp="^[0-9+\\s-]{8,20}$") String phone,
 @NotBlank @Size(max=120) String governorate,
 @NotBlank @Size(max=120) String city,
 @NotBlank @Size(max=1000) String address,
 @Size(max=1000) String notes
) {}
