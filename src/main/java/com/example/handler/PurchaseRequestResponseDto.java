package com.example.handler;

import java.util.UUID;

public record PurchaseRequestResponseDto(
        UUID id,
        String businessKey,
        String status,
        String title
) {}