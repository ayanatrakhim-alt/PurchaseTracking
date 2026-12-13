package com.example.domain;

public class DuplicatePurchaseRequestException extends RuntimeException {
    public DuplicatePurchaseRequestException(String businessKey) {
        super("Duplicate purchase request with business key: " + businessKey);
    }
}
