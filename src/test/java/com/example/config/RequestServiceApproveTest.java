package com.example.config;

import com.example.domain.BudgetCheckPort;
import com.example.domain.DownstreamRejectedException;
import com.example.domain.DownstreamUnavailableException;
import com.example.domain.PurchaseRequest;
import com.example.persistence.PurchaseRequestEntity;
import com.example.persistence.PurchaseRequestJpaRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RequestServiceApproveTest {

    private static PurchaseRequestEntity entity(UUID id, String key, String status, String title) {
        PurchaseRequestEntity e = new PurchaseRequestEntity();
        e.setId(id);
        e.setBusinessKey(key);
        e.setStatus(status);
        e.setTitle(title);
        return e;
    }

    @Test
    void keepsStatusUnchangedWhenDownstreamUnavailable() {
        PurchaseRequestJpaRepository repo = mock(PurchaseRequestJpaRepository.class);
        BudgetCheckPort budget = mock(BudgetCheckPort.class);
        RequestService service = new RequestService(repo, budget);

        UUID id = UUID.randomUUID();
        PurchaseRequestEntity entity = entity(id, "PR-10", "SUBMITTED", "Monitors");
        when(repo.findById(id)).thenReturn(Optional.of(entity));
        doThrow(new DownstreamUnavailableException("timeout"))
                .when(budget).checkBudget(id, "PR-10", "approver-dev");

        assertThrows(DownstreamUnavailableException.class, () -> service.approve(id, "approver-dev"));
        assertEquals("SUBMITTED", entity.getStatus());
        verify(repo, never()).save(any());
    }

    @Test
    void keepsStatusUnchangedWhenDownstreamRejected() {
        PurchaseRequestJpaRepository repo = mock(PurchaseRequestJpaRepository.class);
        BudgetCheckPort budget = mock(BudgetCheckPort.class);
        RequestService service = new RequestService(repo, budget);

        UUID id = UUID.randomUUID();
        PurchaseRequestEntity entity = entity(id, "PR-11", "SUBMITTED", "Keyboards");
        when(repo.findById(id)).thenReturn(Optional.of(entity));
        doThrow(new DownstreamRejectedException("400"))
                .when(budget).checkBudget(id, "PR-11", "approver-dev");

        assertThrows(DownstreamRejectedException.class, () -> service.approve(id, "approver-dev"));
        assertEquals("SUBMITTED", entity.getStatus());
        verify(repo, never()).save(any());
    }

    @Test
    void doesNotCallDownstreamAgainIfAlreadyApproved() {
        PurchaseRequestJpaRepository repo = mock(PurchaseRequestJpaRepository.class);
        BudgetCheckPort budget = mock(BudgetCheckPort.class);
        RequestService service = new RequestService(repo, budget);

        UUID id = UUID.randomUUID();
        PurchaseRequestEntity entity = entity(id, "PR-12", "APPROVED", "Desks");
        when(repo.findById(id)).thenReturn(Optional.of(entity));

        PurchaseRequest result = service.approve(id, "approver-dev");
        assertEquals("APPROVED", result.status());
        verifyNoInteractions(budget);
        verify(repo, never()).save(any());
    }
}