package com.walz.store.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChangeAdminKeyRequest(
 @NotBlank @Size(min=16,max=128) @Pattern(regexp="\\S+",message="Must not contain whitespace") String newKey,
 @NotBlank @Size(min=16,max=128) String confirmKey
) {}
