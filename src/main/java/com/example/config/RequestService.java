package com.example.config;

import com.example.domain.BudgetCheckPort;
import com.example.domain.DuplicatePurchaseRequestException;
import com.example.domain.PurchaseRequest;
import com.example.domain.PurchaseRequestNotFoundException;
import com.example.persistence.PurchaseRequestEntity;
import com.example.persistence.PurchaseRequestJpaRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.logging.Logger;

@Service
public class RequestService {

    private static final Logger log = Logger.getLogger(RequestService.class.getName());

    private final PurchaseRequestJpaRepository repository;
    private final BudgetCheckPort budgetCheckPort;

    public RequestService(PurchaseRequestJpaRepository repository, BudgetCheckPort budgetCheckPort) {
        this.repository = repository;
        this.budgetCheckPort = budgetCheckPort;
    }

    @Transactional
    public PurchaseRequest register(String businessKey, String title) {
        PurchaseRequestEntity entity = new PurchaseRequestEntity();
        entity.setId(UUID.randomUUID());
        entity.setBusinessKey(businessKey);
        entity.setStatus("SUBMITTED");
        entity.setTitle(title);

        try {
            repository.save(entity);
            repository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicatePurchaseRequestException("Purchase request with businessKey '" + businessKey + "' already exists");
        }
        return new PurchaseRequest(entity.getId(), entity.getBusinessKey(), entity.getStatus(), entity.getTitle());
    }

    @Transactional(readOnly = true)
    public PurchaseRequest findById(UUID id) {
        PurchaseRequestEntity entity = repository.findById(id)
                .orElseThrow(() -> new PurchaseRequestNotFoundException("Purchase request with id " + id + " not found"));
        return new PurchaseRequest(entity.getId(), entity.getBusinessKey(), entity.getStatus(), entity.getTitle());
    }

    @Transactional
    @PreAuthorize("hasRole('APPROVER')")
    public PurchaseRequest approve(UUID id, String actorUsername) {
        PurchaseRequestEntity entity = repository.findById(id)
                .orElseThrow(() -> new PurchaseRequestNotFoundException("Purchase request with id " + id + " not found"));

        PurchaseRequest current = new PurchaseRequest(
                entity.getId(), entity.getBusinessKey(), entity.getStatus(), entity.getTitle()
        );

        // Повторный запрос на уже утвержденную заявку не вызывает downstream повторно
        if ("APPROVED".equalsIgnoreCase(current.status())) {
            return current;
        }

        // Обязательная проверка бюджета до изменения статуса
        budgetCheckPort.checkBudget(current.id(), current.businessKey(), actorUsername);

        PurchaseRequest approved = current.approve();
        entity.setStatus(approved.status());
        repository.save(entity);

        log.info("purchaseRequestId=" + id + " actor=" + actorUsername + " approved");
        return approved;
    }
}