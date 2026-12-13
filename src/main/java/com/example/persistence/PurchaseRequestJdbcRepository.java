package com.example.persistence;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class PurchaseRequestJdbcRepository {
    private final JdbcTemplate jdbc;

    public PurchaseRequestJdbcRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(UUID id, String businessKey, String status, String title) {
        jdbc.update("""
            INSERT INTO purchase_request (id, business_key, status, title)
            VALUES (?, ?, ?, ?)
            """, id, businessKey, status, title);
    }

    public int count(String businessKey) {
        Integer n = jdbc.queryForObject(
                "SELECT count(*) FROM purchase_request WHERE business_key = ?",
                Integer.class,
                businessKey);
        return n == null ? 0 : n;
    }
}