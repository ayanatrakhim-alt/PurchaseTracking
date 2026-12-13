package com.example.handler;

public record ErrorResponseDto(
        String code,
        String message,
        String correlationId
) {}