package org.example.crop_d.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.crop_d.dto.agent.AgentRegistrationRequest;
import org.example.crop_d.dto.agent.AgentResponse;
import org.example.crop_d.dto.auth.LoginRequest;
import org.example.crop_d.dto.auth.LoginResponse;
import org.example.crop_d.security.JwtFilter;
import org.example.crop_d.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class)
@AutoConfigureMockMvc(addFilters = false) // Ignore security filters for unit tests
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtFilter jwtFilter;

    @Test
    void testLogin() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("test@test.com");
        req.setPassword("pass");

        LoginResponse res = LoginResponse.builder().token("mock.jwt").email("test@test.com").role("FARMER").build();

        when(authService.login(any(LoginRequest.class))).thenReturn(res);

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("mock.jwt"))
                .andExpect(jsonPath("$.email").value("test@test.com"));
    }

    @Test
    void testRegisterAgent() throws Exception {
        AgentRegistrationRequest req = new AgentRegistrationRequest();
        req.setEmail("agent@test.com");
        req.setPassword("pass");
        req.setFullName("Agent 1");

        AgentResponse res = AgentResponse.builder().email("agent@test.com").status("PENDING").build();

        when(authService.registerAgent(any(AgentRegistrationRequest.class))).thenReturn(res);

        mockMvc.perform(post("/api/v1/auth/register/agent")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("agent@test.com"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }
}
