package com.walz.store.review;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReviewSubmissionRequest(
 @NotBlank @Size(max=120) String customerName,
 @NotBlank @Size(max=120) String governorate,
 @NotBlank @Size(max=1500) String content,
 @Min(1) @Max(5) int rating
) {}
