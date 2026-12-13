package com.example.domain;

import java.util.UUID;

public record PurchaseRequest(
        UUID id,
        String businessKey,
        String status,
        String title
) {
    public PurchaseRequest approve() {
        if ("APPROVED".equalsIgnoreCase(this.status)) {
            throw new InvalidPurchaseRequestStateException("Purchase request is already APPROVED");
        }
        return new PurchaseRequest(this.id, this.businessKey, "APPROVED", this.title);
    }
}