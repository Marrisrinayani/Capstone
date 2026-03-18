package org.example.crop_d.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.crop_d.dto.claim.ClaimFileRequest;
import org.example.crop_d.dto.claim.ClaimResponse;
import org.example.crop_d.dto.claim.ClaimReviewRequest;
import org.example.crop_d.enums.ClaimStatus;
import org.example.crop_d.security.JwtFilter;
import org.example.crop_d.security.SecurityUtils;
import org.example.crop_d.service.ClaimService;
import org.example.crop_d.service.FileUploadService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ClaimController.class)
@AutoConfigureMockMvc(addFilters = false)
class ClaimControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClaimService claimService;

    @MockBean
    private SecurityUtils securityUtils;

    @MockBean
    private FileUploadService fileUploadService;

    @MockBean
    private JwtFilter jwtFilter;

    @Test
    void testFileClaim() throws Exception {
        ClaimFileRequest req = new ClaimFileRequest();
        req.setSubscriptionId(1L);
        req.setClaimAmount(BigDecimal.TEN);

        when(securityUtils.getCurrentUserId()).thenReturn(2L);

        ClaimResponse res = ClaimResponse.builder().claimId(100L).build();
        when(claimService.fileClaim(any(ClaimFileRequest.class), eq(2L))).thenReturn(res);

        mockMvc.perform(post("/api/v1/claims")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.claimId").value(100));
    }

    @Test
    void testApproveClaim() throws Exception {
        ClaimReviewRequest req = new ClaimReviewRequest();
        req.setApprovedAmount(BigDecimal.TEN);
        req.setReviewNotes("Approved");

        when(securityUtils.getCurrentUserId()).thenReturn(2L);

        ClaimResponse res = ClaimResponse.builder().claimId(100L).status("APPROVED").build();
        when(claimService.approveClaim(any(Long.class), any(ClaimReviewRequest.class), eq(2L))).thenReturn(res);

        mockMvc.perform(put("/api/v1/claims/100/approve")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void testGetAgentClaims() throws Exception {
        when(securityUtils.getCurrentUserId()).thenReturn(1L);

        ClaimResponse res = ClaimResponse.builder().claimId(100L).build();
        when(claimService.getAgentClaims(1L)).thenReturn(List.of(res));

        mockMvc.perform(get("/api/v1/claims/agent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].claimId").value(100));
    }

    @Test
    void testGetClaimsByStatus() throws Exception {
        when(securityUtils.getCurrentUserId()).thenReturn(1L);
        ClaimResponse res = ClaimResponse.builder().claimId(100L).status("PENDING").build();
        
        when(claimService.getClaimsByStatus(ClaimStatus.PENDING, 1L)).thenReturn(List.of(res));

        mockMvc.perform(get("/api/v1/claims/status/PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }
}
