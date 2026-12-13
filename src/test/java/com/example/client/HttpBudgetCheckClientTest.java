package com.example.client;

import com.example.config.DownstreamProperties;
import com.example.domain.DownstreamRejectedException;
import com.example.domain.DownstreamUnavailableException;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.net.InetSocketAddress;
import java.net.URI;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class HttpBudgetCheckClientTest {

    @Test
    void timesOutAt200msWhenServerSleepsOneSecond() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/budget-checks", ex -> {
            try {
                Thread.sleep(1000);
                ex.sendResponseHeaders(204, -1);
            } catch (InterruptedException ignored) {
            } finally {
                ex.close();
            }
        });
        server.start();

        try {
            URI baseUri = URI.create("http://127.0.0.1:" + server.getAddress().getPort());
            DownstreamProperties props = new DownstreamProperties(baseUri, Duration.ofMillis(200));
            RestClient restClient = DownstreamClientConfig.createRestClient(RestClient.builder(), props);
            HttpBudgetCheckClient client = new HttpBudgetCheckClient(restClient);

            assertThrows(DownstreamUnavailableException.class,
                    () -> client.checkBudget(UUID.randomUUID(), "PR-100", "approver-dev"));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void maps503ToUnavailableWithoutRetryingPost() throws Exception {
        AtomicInteger calls = new AtomicInteger(0);
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/budget-checks", ex -> {
            calls.incrementAndGet();
            ex.sendResponseHeaders(503, -1);
            ex.close();
        });
        server.start();

        try {
            URI baseUri = URI.create("http://127.0.0.1:" + server.getAddress().getPort());
            DownstreamProperties props = new DownstreamProperties(baseUri, Duration.ofSeconds(2));
            RestClient restClient = DownstreamClientConfig.createRestClient(RestClient.builder(), props);
            HttpBudgetCheckClient client = new HttpBudgetCheckClient(restClient);

            assertThrows(DownstreamUnavailableException.class,
                    () -> client.checkBudget(UUID.randomUUID(), "PR-100", "approver-dev"));
            assertEquals(1, calls.get());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void maps400ToRejectedWithoutRetryingPost() throws Exception {
        AtomicInteger calls = new AtomicInteger(0);
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/budget-checks", ex -> {
            calls.incrementAndGet();
            ex.sendResponseHeaders(400, -1);
            ex.close();
        });
        server.start();

        try {
            URI baseUri = URI.create("http://127.0.0.1:" + server.getAddress().getPort());
            DownstreamProperties props = new DownstreamProperties(baseUri, Duration.ofSeconds(2));
            RestClient restClient = DownstreamClientConfig.createRestClient(RestClient.builder(), props);
            HttpBudgetCheckClient client = new HttpBudgetCheckClient(restClient);

            assertThrows(DownstreamRejectedException.class,
                    () -> client.checkBudget(UUID.randomUUID(), "PR-100", "approver-dev"));
            assertEquals(1, calls.get());
        } finally {
            server.stop(0);
        }
    }
}