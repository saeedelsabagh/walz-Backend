package com.walz.store.analytics;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record SiteVisitRequest(@NotBlank @Pattern(regexp = "^[a-fA-F0-9-]{36}$") String browserId) {}
