package com.example;

import com.example.config.Application;
import com.example.config.RequestService;
import com.example.domain.DuplicatePurchaseRequestException;
import com.example.persistence.PurchaseRequestJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = Application.class)
class TransactionIntegrationTest {

    @Autowired
    private RequestService service;

    @Autowired
    private PurchaseRequestJpaRepository repository;

    @Test
    void rejectsDuplicateBusinessKeyAndKeepsSingleRow() {
        String key = "PR-TX-" + System.nanoTime();
        service.register(key, "First purchase request");

        assertThrows(DuplicatePurchaseRequestException.class,
                () -> service.register(key, "Duplicate purchase request"));

        long matching = repository.findAll().stream()
                .filter(e -> key.equals(e.getBusinessKey()))
                .count();
        assertEquals(1L, matching);
    }
}