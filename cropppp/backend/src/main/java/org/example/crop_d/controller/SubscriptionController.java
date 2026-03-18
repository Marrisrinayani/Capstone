package org.example.crop_d.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.crop_d.dto.policy.SubscriptionRequest;
import org.example.crop_d.dto.policy.SubscriptionResponse;
import org.example.crop_d.security.SecurityUtils;
import org.example.crop_d.service.SubscriptionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Subscription Controller
 * Unified controller for policy subscription operations with role-based method
 * access
 */
@RestController
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
@Tag(name = "Subscriptions", description = "Policy subscription endpoints for all roles")
@SecurityRequirement(name = "Bearer Authentication")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final SecurityUtils securityUtils;

    // ==================== SUBSCRIPTION CREATION (AGENT) ====================

    @PostMapping
    @PreAuthorize("hasAnyRole('AGENT', 'FARMER')")
    @Operation(summary = "Create subscription", description = "Sell policy to farmer (Agent) or Apply (Farmer)")
    public ResponseEntity<SubscriptionResponse> createSubscription(@RequestBody SubscriptionRequest request) {
        Long initiatorId = securityUtils.getCurrentUserId();
        SubscriptionResponse response = subscriptionService.createSubscription(request, initiatorId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/agent")
    @PreAuthorize("hasRole('AGENT')")
    @Operation(summary = "Get agent's subscriptions", description = "Get all subscriptions sold by logged-in agent (Agent only)")
    public ResponseEntity<List<SubscriptionResponse>> getAgentSubscriptions() {
        Long agentId = securityUtils.getCurrentUserId();
        List<SubscriptionResponse> subscriptions = subscriptionService.getAgentSubscriptions(agentId);
        return ResponseEntity.ok(subscriptions);
    }

    // ==================== SUBSCRIPTION QUERIES (MULTIPLE ROLES)
    // ====================

    @GetMapping("/{subscriptionId}")
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN', 'CLAIM_OFFICER')")
    @Operation(summary = "Get subscription by ID", description = "Get subscription details (Agent/Admin/Claim Officer)")
    public ResponseEntity<SubscriptionResponse> getSubscriptionById(@PathVariable Long subscriptionId) {
        SubscriptionResponse subscription = subscriptionService.getSubscriptionById(subscriptionId);
        return ResponseEntity.ok(subscription);
    }

    @GetMapping("/farmer/{farmerId}")
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN', 'CLAIM_OFFICER', 'FARMER')")
    @Operation(summary = "Get farmer's subscriptions", description = "Get all subscriptions for a specific farmer (Agent/Admin/Claim Officer/Farmer)")
    public ResponseEntity<List<SubscriptionResponse>> getFarmerSubscriptions(@PathVariable Long farmerId) {
        List<SubscriptionResponse> subscriptions = subscriptionService.getFarmerSubscriptions(farmerId);
        return ResponseEntity.ok(subscriptions);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all subscriptions", description = "Get all subscriptions in the system (Admin only)")
    public ResponseEntity<List<SubscriptionResponse>> getAllSubscriptions() {
        List<SubscriptionResponse> subscriptions = subscriptionService.getAllSubscriptions();
        return ResponseEntity.ok(subscriptions);
    }
}
