package com.customercareai.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @NotBlank @Size(max = 160) String businessName,
    @NotBlank String businessType,
    @NotBlank @Size(max = 120) String fullName,
    @NotBlank @Email @Size(max = 190) String email,
    @NotBlank @Size(min = 12, max = 72) String password
) {}
