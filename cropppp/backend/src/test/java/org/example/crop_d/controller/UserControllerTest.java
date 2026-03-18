package org.example.crop_d.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.crop_d.dto.admin.ClaimOfficerRegistrationRequest;
import org.example.crop_d.dto.admin.UserResponse;
import org.example.crop_d.dto.agent.AgentResponse;
import org.example.crop_d.dto.farmer.FarmerRegistrationRequest;
import org.example.crop_d.dto.farmer.FarmerResponse;
import org.example.crop_d.security.JwtFilter;
import org.example.crop_d.security.SecurityUtils;
import org.example.crop_d.service.AdminService;
import org.example.crop_d.service.AgentService;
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
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = UserController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AgentService agentService;

    @MockBean
    private AdminService adminService;

    @MockBean
    private SecurityUtils securityUtils;

    @MockBean
    private JwtFilter jwtFilter;

    @Test
    void testGetPendingAgents() throws Exception {
        AgentResponse res = AgentResponse.builder().email("pending@test.com").status("PENDING").build();
        when(agentService.getPendingAgents()).thenReturn(List.of(res));

        mockMvc.perform(get("/api/v1/users/agents/pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("pending@test.com"));
    }

    @Test
    void testApproveAgent() throws Exception {
        when(securityUtils.getCurrentUserId()).thenReturn(2L);
        AgentResponse res = AgentResponse.builder().email("agent@test.com").status("ACTIVE").build();
        when(agentService.approveAgent(1L, 2L)).thenReturn(res);

        mockMvc.perform(put("/api/v1/users/agents/1/approve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void testRegisterClaimOfficer() throws Exception {
        ClaimOfficerRegistrationRequest req = new ClaimOfficerRegistrationRequest();
        req.setEmail("officer@test.com");
        req.setPassword("pass");

        UserResponse res = UserResponse.builder().email("officer@test.com").role("CLAIM_OFFICER").build();
        when(adminService.registerClaimOfficer(any(ClaimOfficerRegistrationRequest.class))).thenReturn(res);

        mockMvc.perform(post("/api/v1/users/claim-officers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("officer@test.com"));
    }

    @Test
    void testOnboardFarmer() throws Exception {
        when(securityUtils.getCurrentUserId()).thenReturn(1L);
        FarmerRegistrationRequest req = new FarmerRegistrationRequest();
        req.setEmail("farmer@test.com");
        req.setPassword("pass");

        FarmerResponse res = FarmerResponse.builder().email("farmer@test.com").build();
        when(agentService.onboardFarmer(any(FarmerRegistrationRequest.class), eq(1L))).thenReturn(res);

        mockMvc.perform(post("/api/v1/users/farmers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("farmer@test.com"));
    }
}
