package com.example.domain;

import java.util.UUID;

public interface BudgetCheckPort {
    void checkBudget(UUID purchaseRequestId, String businessKey, String actor);
}