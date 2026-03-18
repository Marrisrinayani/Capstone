package org.example.crop_d.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.crop_d.dto.policy.PolicyRequest;
import org.example.crop_d.dto.policy.PolicyResponse;
import org.example.crop_d.security.SecurityUtils;
import org.example.crop_d.service.PolicyService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Policy Controller
 * Unified controller for policy catalog operations with role-based method
 * access
 */
@RestController
@RequestMapping("/api/v1/policies")
@RequiredArgsConstructor
@Tag(name = "Policies", description = "Policy catalog endpoints for all roles")
@SecurityRequirement(name = "Bearer Authentication")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
public class PolicyController {

    private final PolicyService policyService;
    private final SecurityUtils securityUtils;

    // ==================== POLICY QUERIES (MULTIPLE ROLES) ====================

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'CLAIM_OFFICER', 'FARMER')")
    @Operation(summary = "Get all active policies", description = "Get all active insurance policies (Admin/Agent/Claim Officer/Farmer)")
    public ResponseEntity<List<PolicyResponse>> getAllActivePolicies() {
        List<PolicyResponse> policies = policyService.getAllActivePolicies();
        return ResponseEntity.ok(policies);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all policies", description = "Get all policies including inactive (Admin only)")
    public ResponseEntity<List<PolicyResponse>> getAllPolicies() {
        List<PolicyResponse> policies = policyService.getAllPolicies();
        return ResponseEntity.ok(policies);
    }

    @GetMapping("/paginated")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get paginated policies", description = "Get policies with pagination for admin dashboard (Admin only)")
    public ResponseEntity<org.example.crop_d.dto.common.PageResponse<PolicyResponse>> getPoliciesPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        org.example.crop_d.dto.common.PageResponse<PolicyResponse> policies = policyService.getPoliciesPaginated(page, size);
        return ResponseEntity.ok(policies);
    }

    @GetMapping("/{policyId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'CLAIM_OFFICER', 'FARMER')")
    @Operation(summary = "Get policy by ID", description = "Get policy details by ID (Admin/Agent/Claim Officer/Farmer)")
    public ResponseEntity<PolicyResponse> getPolicyById(@PathVariable Long policyId) {
        PolicyResponse policy = policyService.getPolicyById(policyId);
        return ResponseEntity.ok(policy);
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'CLAIM_OFFICER', 'FARMER')")
    @Operation(summary = "Search policies", description = "Search policies by crop type (Admin/Agent/Claim Officer/Farmer)")
    public ResponseEntity<List<PolicyResponse>> searchByCropType(@RequestParam String cropType) {
        List<PolicyResponse> policies = policyService.searchByCropType(cropType);
        return ResponseEntity.ok(policies);
    }

    // ==================== POLICY MANAGEMENT (ADMIN ONLY) ====================

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create policy", description = "Create new insurance policy (Admin only)")
    public ResponseEntity<PolicyResponse> createPolicy(@RequestBody PolicyRequest request) {
        PolicyResponse response = policyService.createPolicy(request, securityUtils.getCurrentUser());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{policyId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update policy", description = "Update existing policy (Admin only)")
    public ResponseEntity<PolicyResponse> updatePolicy(
            @PathVariable Long policyId,
            @RequestBody PolicyRequest request) {
        PolicyResponse response = policyService.updatePolicy(policyId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{policyId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Deactivate policy", description = "Soft delete policy by deactivating it (Admin only)")
    public ResponseEntity<Void> deactivatePolicy(@PathVariable Long policyId) {
        policyService.deactivatePolicy(policyId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{policyId}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activate policy", description = "Reactivate deactivated policy (Admin only)")
    public ResponseEntity<Void> activatePolicy(@PathVariable Long policyId) {
        policyService.activatePolicy(policyId);
        return ResponseEntity.noContent().build();
    }
}
