package com.example.domain;

public class InvalidPurchaseRequestStateException extends RuntimeException {
    public InvalidPurchaseRequestStateException(String message) {
        super(message);
    }
}