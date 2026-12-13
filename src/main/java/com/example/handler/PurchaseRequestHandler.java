package com.example.handler;

import com.example.config.RequestService;
import com.example.domain.PurchaseRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/purchase-requests")
@Tag(name = "Purchase Requests", description = "Управление заявками на закупку")
public class PurchaseRequestHandler {

    private final RequestService service;

    public PurchaseRequestHandler(RequestService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Создать заявку на закупку")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Заявка создана"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
            @ApiResponse(responseCode = "401", description = "Требуется токен"),
            @ApiResponse(responseCode = "409", description = "Дубликат businessKey")
    })
    public ResponseEntity<PurchaseRequestResponseDto> create(@Valid @RequestBody CreatePurchaseRequestDto dto) {
        PurchaseRequest created = service.register(dto.businessKey(), dto.title());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toDto(created));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить заявку на закупку по ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Заявка найдена"),
            @ApiResponse(responseCode = "400", description = "Некорректный UUID"),
            @ApiResponse(responseCode = "401", description = "Требуется токен"),
            @ApiResponse(responseCode = "404", description = "Заявка не найдена")
    })
    public ResponseEntity<PurchaseRequestResponseDto> getById(@PathVariable UUID id) {
        PurchaseRequest found = service.findById(id);
        return ResponseEntity.ok(toDto(found));
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "Утвердить заявку на закупку (только APPROVER)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Заявка утверждена"),
            @ApiResponse(responseCode = "400", description = "Некорректный UUID"),
            @ApiResponse(responseCode = "401", description = "Требуется токен"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав (нужна роль APPROVER)"),
            @ApiResponse(responseCode = "404", description = "Заявка не найдена"),
            @ApiResponse(responseCode = "422", description = "Внешний сервис отклонил проверку бюджета"),
            @ApiResponse(responseCode = "503", description = "Внешний сервис недоступен или таймаут")
    })
    public ResponseEntity<PurchaseRequestResponseDto> approve(
            @PathVariable UUID id,
            Authentication authentication) {
        PurchaseRequest updated = service.approve(id, authentication.getName());
        return ResponseEntity.ok(toDto(updated));
    }

    private PurchaseRequestResponseDto toDto(PurchaseRequest domain) {
        return new PurchaseRequestResponseDto(
                domain.id(),
                domain.businessKey(),
                domain.status(),
                domain.title()
        );
    }
}