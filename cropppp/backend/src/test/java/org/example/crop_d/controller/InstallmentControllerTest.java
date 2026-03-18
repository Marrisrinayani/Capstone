package org.example.crop_d.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.crop_d.dto.installment.InstallmentResponse;
import org.example.crop_d.dto.installment.PaymentRequest;
import org.example.crop_d.security.JwtFilter;
import org.example.crop_d.service.InstallmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = InstallmentController.class)
@AutoConfigureMockMvc(addFilters = false)
class InstallmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private InstallmentService installmentService;

    @MockBean
    private org.example.crop_d.repository.PolicySubscriptionRepository subscriptionRepository;

    @MockBean
    private JwtFilter jwtFilter;

    @Test
    void testGetInstallments() throws Exception {
        InstallmentResponse res = InstallmentResponse.builder().installmentId(10L).build();
        when(installmentService.getSubscriptionInstallments(1L)).thenReturn(List.of(res));

        mockMvc.perform(get("/api/v1/installments/subscription/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].installmentId").value(10));
    }

    @Test
    void testPayInstallment() throws Exception {
        PaymentRequest req = new PaymentRequest();
        req.setPaymentReference("TXN123");

        InstallmentResponse res = InstallmentResponse.builder().installmentId(10L).status("PAID").build();
        
        when(installmentService.payInstallment(any(Long.class), any(PaymentRequest.class))).thenReturn(res);

        mockMvc.perform(post("/api/v1/installments/10/pay")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"));
    }
}
