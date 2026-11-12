package com.walz.store.push;
import jakarta.validation.constraints.*;
public record PushSubscriptionRequest(@NotBlank @Size(max=2000) String endpoint, @NotBlank @Size(max=500) String p256dh, @NotBlank @Size(max=200) String auth) {}
