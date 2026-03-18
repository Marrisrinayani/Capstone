package org.example.crop_d.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.crop_d.dto.common.PageResponse;
import org.example.crop_d.dto.policy.PolicyRequest;
import org.example.crop_d.dto.policy.PolicyResponse;
import org.example.crop_d.entity.User;
import org.example.crop_d.security.JwtFilter;
import org.example.crop_d.security.SecurityUtils;
import org.example.crop_d.service.PolicyService;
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
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PolicyController.class)
@AutoConfigureMockMvc(addFilters = false)
class PolicyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PolicyService policyService;

    @MockBean
    private SecurityUtils securityUtils;

    @MockBean
    private JwtFilter jwtFilter;

    @Test
    void testGetAllActivePolicies() throws Exception {
        PolicyResponse res = PolicyResponse.builder().policyCode("P1").build();
        when(policyService.getAllActivePolicies()).thenReturn(List.of(res));

        mockMvc.perform(get("/api/v1/policies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].policyCode").value("P1"));
    }

    @Test
    void testGetPoliciesPaginated() throws Exception {
        PolicyResponse res = PolicyResponse.builder().policyCode("P1").build();
        PageResponse<PolicyResponse> page = PageResponse.<PolicyResponse>builder().content(List.of(res)).totalElements(1L).build();
        when(policyService.getPoliciesPaginated(0, 5)).thenReturn(page);

        mockMvc.perform(get("/api/v1/policies/paginated?page=0&size=5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].policyCode").value("P1"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void testCreatePolicy() throws Exception {
        PolicyRequest req = new PolicyRequest();
        req.setPolicyCode("NEW_P");
        req.setPolicyName("New Policy");
        req.setCoverageAmount(BigDecimal.valueOf(100));

        User mockUser = new User();
        when(securityUtils.getCurrentUser()).thenReturn(mockUser);
        
        PolicyResponse res = PolicyResponse.builder().policyId(1L).policyCode("NEW_P").build();
        when(policyService.createPolicy(any(PolicyRequest.class), any(User.class))).thenReturn(res);

        mockMvc.perform(post("/api/v1/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.policyCode").value("NEW_P"));
    }

    @Test
    void testDeactivatePolicy() throws Exception {
        doNothing().when(policyService).deactivatePolicy(1L);

        mockMvc.perform(delete("/api/v1/policies/1"))
                .andExpect(status().isNoContent());
    }
}
