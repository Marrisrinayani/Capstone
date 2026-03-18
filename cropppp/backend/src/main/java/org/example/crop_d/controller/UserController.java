package org.example.crop_d.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.crop_d.dto.admin.ClaimOfficerRegistrationRequest;
import org.example.crop_d.dto.admin.UserResponse;
import org.example.crop_d.dto.agent.AgentResponse;
import org.example.crop_d.dto.farmer.FarmerRegistrationRequest;
import org.example.crop_d.dto.farmer.FarmerResponse;
import org.example.crop_d.security.SecurityUtils;
import org.example.crop_d.service.AdminService;
import org.example.crop_d.service.AgentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * User Controller
 * Handles all user management operations with role-based access control
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "User management endpoints for all roles")
@SecurityRequirement(name = "Bearer Authentication")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
public class UserController {

    private final AgentService agentService;
    private final AdminService adminService;
    private final SecurityUtils securityUtils;

    // ==================== AGENT MANAGEMENT ====================

    @GetMapping("/agents/pending")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get pending agents", description = "Get all agents pending approval (Admin only)")
    public ResponseEntity<List<AgentResponse>> getPendingAgents() {
        List<AgentResponse> agents = agentService.getPendingAgents();
        return ResponseEntity.ok(agents);
    }

    @PutMapping("/agents/{agentId}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Approve agent", description = "Approve agent application (Admin only)")
    public ResponseEntity<AgentResponse> approveAgent(@PathVariable Long agentId) {
        Long adminId = securityUtils.getCurrentUserId();
        AgentResponse response = agentService.approveAgent(agentId, adminId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/agents/{agentId}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Reject agent", description = "Reject agent application (Admin only)")
    public ResponseEntity<Void> rejectAgent(@PathVariable Long agentId) {
        Long adminId = securityUtils.getCurrentUserId();
        agentService.rejectAgent(agentId, adminId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/agents")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all active agents", description = "Get all active agents (Admin only)")
    public ResponseEntity<List<UserResponse>> getAllApprovedAgents() {
        List<UserResponse> agents = adminService.getAllApprovedAgents();
        return ResponseEntity.ok(agents);
    }

    @DeleteMapping("/agents/{agentId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Remove agent", description = "Deactivate an agent (Admin only)")
    public ResponseEntity<Void> removeAgent(@PathVariable Long agentId) {
        adminService.removeAgent(agentId);
        return ResponseEntity.noContent().build();
    }

    // ==================== CLAIM OFFICER MANAGEMENT ====================

    @PostMapping("/claim-officers")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Register claim officer", description = "Register new claim officer (Admin only)")
    public ResponseEntity<UserResponse> registerClaimOfficer(
            @RequestBody ClaimOfficerRegistrationRequest request) {
        UserResponse response = adminService.registerClaimOfficer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/claim-officers")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all claim officers", description = "Get list of all claim officers (Admin only)")
    public ResponseEntity<List<UserResponse>> getAllClaimOfficers() {
        List<UserResponse> officers = adminService.getAllClaimOfficers();
        return ResponseEntity.ok(officers);
    }

    @DeleteMapping("/claim-officers/{officerId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Remove claim officer", description = "Deactivate a claim officer (Admin only)")
    public ResponseEntity<Void> removeClaimOfficer(@PathVariable Long officerId) {
        adminService.removeClaimOfficer(officerId);
        return ResponseEntity.noContent().build();
    }

    // ==================== FARMER MANAGEMENT ====================

    @PostMapping("/farmers")
    @PreAuthorize("hasRole('AGENT')")
    @Operation(summary = "Onboard farmer", description = "Register new farmer (Agent only)")
    public ResponseEntity<FarmerResponse> onboardFarmer(@RequestBody FarmerRegistrationRequest request) {
        Long agentId = securityUtils.getCurrentUserId();
        FarmerResponse response = agentService.onboardFarmer(request, agentId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/farmers")
    @PreAuthorize("hasRole('AGENT')")
    @Operation(summary = "Get agent's farmers", description = "Get all farmers assigned to logged-in agent (Agent only)")
    public ResponseEntity<List<FarmerResponse>> getAgentFarmers() {
        Long agentId = securityUtils.getCurrentUserId();
        List<FarmerResponse> farmers = agentService.getAgentFarmers(agentId);
        return ResponseEntity.ok(farmers);
    }

    @GetMapping("/farmers/{farmerId}")
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN')")
    @Operation(summary = "Get farmer by ID", description = "Get farmer details (Agent/Admin)")
    public ResponseEntity<FarmerResponse> getFarmerById(@PathVariable Long farmerId) {
        // Implementation would go in AgentService
        return ResponseEntity.ok().build();
    }
}
