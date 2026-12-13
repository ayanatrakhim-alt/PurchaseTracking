package com.example;

import com.example.config.Application;
import com.example.config.RequestService;
import com.example.config.SecurityConfig;
import com.example.domain.PurchaseRequest;
import com.example.handler.PurchaseRequestHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PurchaseRequestHandler.class)
@ContextConfiguration(classes = {Application.class, SecurityConfig.class, PurchaseRequestHandler.class})
class SecurityRulesTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private RequestService service;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void noTokenGets401() throws Exception {
        mvc.perform(get("/api/v1/purchase-requests/" + UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void buyerCannotApproveGets403() throws Exception {
        mvc.perform(post("/api/v1/purchase-requests/" + UUID.randomUUID() + "/approve")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_BUYER"))))
                .andExpect(status().isForbidden());
        verifyNoInteractions(service);
    }

    @Test
    void approverCanApproveGets200() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.approve(any(), any())).thenReturn(
                new PurchaseRequest(id, "PR-1", "Laptop", "APPROVED")
        );

        mvc.perform(post("/api/v1/purchase-requests/" + id + "/approve")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_APPROVER"))))
                .andExpect(status().isOk());
    }
}