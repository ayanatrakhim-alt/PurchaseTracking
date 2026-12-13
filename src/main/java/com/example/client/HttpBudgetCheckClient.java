package com.example.client;

import com.example.domain.BudgetCheckPort;
import com.example.domain.DownstreamRejectedException;
import com.example.domain.DownstreamUnavailableException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.UUID;

@Component
public class HttpBudgetCheckClient implements BudgetCheckPort {

    private final RestClient restClient;

    public HttpBudgetCheckClient(RestClient downstreamRestClient) {
        this.restClient = downstreamRestClient;
    }

    @Override
    public void checkBudget(UUID purchaseRequestId, String businessKey, String actor) {
        try {
            restClient.post()
                    .uri("/budget-checks")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new BudgetCheckRequest(purchaseRequestId, businessKey, actor))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException ex) {
            throw mapStatus(ex.getStatusCode().value());
        } catch (ResourceAccessException ex) {
            throw new DownstreamUnavailableException("downstream timeout or connection failure");
        }
    }

    static RuntimeException mapStatus(int status) {
        if (status == 429 || status >= 500) {
            return new DownstreamUnavailableException("downstream " + status);
        }
        return new DownstreamRejectedException("downstream " + status);
    }

    private record BudgetCheckRequest(UUID purchaseRequestId, String businessKey, String actor) {}
}