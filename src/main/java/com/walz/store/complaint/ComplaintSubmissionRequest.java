package com.walz.store.complaint;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ComplaintSubmissionRequest(
 @NotBlank @Size(max = 3000) String message
) {}
