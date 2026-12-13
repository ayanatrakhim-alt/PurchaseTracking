package com.example.domain;

public class PurchaseRequestNotFoundException extends RuntimeException {
    public PurchaseRequestNotFoundException(String message) {
        super(message);
    }
}