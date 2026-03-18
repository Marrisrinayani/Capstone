package org.example.crop_d.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.crop_d.dto.policy.SubscriptionRequest;
import org.example.crop_d.dto.policy.SubscriptionResponse;
import org.example.crop_d.security.JwtFilter;
import org.example.crop_d.security.SecurityUtils;
import org.example.crop_d.service.SubscriptionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = SubscriptionController.class)
@AutoConfigureMockMvc(addFilters = false)
class SubscriptionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SubscriptionService subscriptionService;

    @MockBean
    private SecurityUtils securityUtils;

    @MockBean
    private JwtFilter jwtFilter;

    @Test
    void testCreateSubscription() throws Exception {
        SubscriptionRequest req = new SubscriptionRequest();
        req.setPolicyId(1L);
        req.setFarmerId(2L);

        when(securityUtils.getCurrentUserId()).thenReturn(3L);

        SubscriptionResponse res = SubscriptionResponse.builder()
                .subscriptionId(10L).policyId(1L).farmerId(2L).build();

        when(subscriptionService.createSubscription(any(SubscriptionRequest.class), eq(3L))).thenReturn(res);

        mockMvc.perform(post("/api/v1/subscriptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subscriptionId").value(10));
    }

    @Test
    void testGetFarmerSubscriptions() throws Exception {
        SubscriptionResponse res = SubscriptionResponse.builder()
                .subscriptionId(10L).farmerId(2L).build();
        when(subscriptionService.getFarmerSubscriptions(2L)).thenReturn(List.of(res));

        mockMvc.perform(get("/api/v1/subscriptions/farmer/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].farmerId").value(2));
    }

    @Test
    void testGetSubscriptionById() throws Exception {
        SubscriptionResponse res = SubscriptionResponse.builder()
                .subscriptionId(10L).build();
        when(subscriptionService.getSubscriptionById(10L)).thenReturn(res);

        mockMvc.perform(get("/api/v1/subscriptions/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subscriptionId").value(10));
    }
}
