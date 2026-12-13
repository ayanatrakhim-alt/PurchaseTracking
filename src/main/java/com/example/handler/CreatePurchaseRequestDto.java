package com.example.handler;

import jakarta.validation.constraints.NotBlank;

public record CreatePurchaseRequestDto(
        @NotBlank(message = "Business key cannot be empty")
        String businessKey,

        @NotBlank(message = "Title cannot be empty")
        String title
) {}