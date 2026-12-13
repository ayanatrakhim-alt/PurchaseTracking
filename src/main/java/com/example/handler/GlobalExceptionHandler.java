package com.example.handler;

import com.example.domain.DownstreamRejectedException;
import com.example.domain.DownstreamUnavailableException;
import com.example.domain.DuplicatePurchaseRequestException;
import com.example.domain.InvalidPurchaseRequestStateException;
import com.example.domain.PurchaseRequestNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.logging.Level;
import java.util.logging.Logger;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = Logger.getLogger(GlobalExceptionHandler.class.getName());

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> handleValidation(MethodArgumentNotValidException ex) {
        var fieldError = ex.getBindingResult().getFieldError();
        String message = fieldError != null
                ? fieldError.getField() + " " + fieldError.getDefaultMessage()
                : "validation failed";
        return buildResponse(HttpStatus.BAD_REQUEST, "VALIDATION", message);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDto> handleTypeMismatch() {
        return buildResponse(HttpStatus.BAD_REQUEST, "VALIDATION", "id must be a UUID");
    }

    @ExceptionHandler(PurchaseRequestNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleNotFound(PurchaseRequestNotFoundException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, "NOT_FOUND", ex.getMessage());
    }

    @ExceptionHandler(DuplicatePurchaseRequestException.class)
    public ResponseEntity<ErrorResponseDto> handleDuplicate(DuplicatePurchaseRequestException ex) {
        return buildResponse(HttpStatus.CONFLICT, "DUPLICATE", ex.getMessage());
    }

    @ExceptionHandler(InvalidPurchaseRequestStateException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidState(InvalidPurchaseRequestStateException ex) {
        return buildResponse(HttpStatus.CONFLICT, "INVALID_STATE", ex.getMessage());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponseDto> handleUnsupported() {
        return buildResponse(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "UNSUPPORTED", "unsupported media type");
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponseDto> handleAuthException() {
        return buildResponse(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED", "bad username or password");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponseDto> handleAccessDenied() {
        return buildResponse(HttpStatus.FORBIDDEN, "FORBIDDEN", "not allowed for your role");
    }

    @ExceptionHandler(DownstreamUnavailableException.class)
    public ResponseEntity<ErrorResponseDto> handleDownstreamUnavailable() {
        log.warning("downstream unavailable");
        return buildResponse(HttpStatus.SERVICE_UNAVAILABLE, "DOWNSTREAM", "downstream unavailable");
    }

    @ExceptionHandler(DownstreamRejectedException.class)
    public ResponseEntity<ErrorResponseDto> handleDownstreamRejected() {
        log.warning("downstream rejected the request");
        return buildResponse(HttpStatus.UNPROCESSABLE_ENTITY, "DOWNSTREAM_REJECTED", "downstream rejected the request");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGeneral(Exception ex) {
        String correlationId = CorrelationFilter.currentCorrelationId();
        log.log(Level.SEVERE, "Unexpected error", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .header(CorrelationFilter.HEADER_NAME, correlationId)
                .body(new ErrorResponseDto("INTERNAL", "unexpected error", correlationId));
    }

    private ResponseEntity<ErrorResponseDto> buildResponse(HttpStatus status, String code, String message) {
        String correlationId = CorrelationFilter.currentCorrelationId();
        return ResponseEntity.status(status)
                .header(CorrelationFilter.HEADER_NAME, correlationId)
                .body(new ErrorResponseDto(code, message, correlationId));
    }
}