package org.example.crop_d.service;

import lombok.RequiredArgsConstructor;
import org.example.crop_d.dto.common.PageResponse;
import org.example.crop_d.dto.policy.PolicyRequest;
import org.example.crop_d.dto.policy.PolicyResponse;
import org.example.crop_d.entity.Policy;
import org.example.crop_d.entity.User;
import org.example.crop_d.exception.ResourceNotFoundException;
import org.example.crop_d.repository.PolicyRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Policy Service
 * Handles policy catalog operations
 */
@Service
@RequiredArgsConstructor
public class PolicyService {

    private final PolicyRepository policyRepository;

    /**
     * Get all active policies
     */
    public List<PolicyResponse> getAllActivePolicies() {
        List<Policy> policies = policyRepository.findByIsActive(true);
        return policies.stream()
                .map(this::mapToPolicyResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all policies (including inactive)
     */
    public List<PolicyResponse> getAllPolicies() {
        List<Policy> policies = policyRepository.findAll();
        return policies.stream()
                .map(this::mapToPolicyResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get paginated policies for admin dashboard
     */
    public PageResponse<PolicyResponse> getPoliciesPaginated(int page, int size) {
        // Default size to 5 if not provided or invalid
        if (size <= 0) {
            size = 5;
        }
        
        // Create pageable with sorting by creation date (newest first)
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        
        // Get paginated results
        Page<Policy> policyPage = policyRepository.findAll(pageable);
        
        // Map to response DTOs
        List<PolicyResponse> policyResponses = policyPage.getContent().stream()
                .map(this::mapToPolicyResponse)
                .collect(Collectors.toList());
        
        // Build pagination response
        return PageResponse.<PolicyResponse>builder()
                .content(policyResponses)
                .currentPage(policyPage.getNumber())
                .totalPages(policyPage.getTotalPages())
                .totalElements(policyPage.getTotalElements())
                .size(policyPage.getSize())
                .first(policyPage.isFirst())
                .last(policyPage.isLast())
                .hasNext(policyPage.hasNext())
                .hasPrevious(policyPage.hasPrevious())
                .build();
    }

    /**
     * Get policy by ID
     */
    public PolicyResponse getPolicyById(Long policyId) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new ResourceNotFoundException("Policy not found"));
        return mapToPolicyResponse(policy);
    }

    /**
     * Create new policy
     */
    @Transactional
    public PolicyResponse createPolicy(PolicyRequest request, User createdBy) {
        // Check if policy code already exists
        if (policyRepository.findByPolicyCode(request.getPolicyCode()).isPresent()) {
            throw new IllegalArgumentException("Policy code already exists");
        }

        Policy policy = Policy.builder()
                .policyCode(request.getPolicyCode())
                .policyName(request.getPolicyName())
                .cropType(request.getCropType())
                .coverageAmount(request.getCoverageAmount())
                .premiumPercentage(request.getPremiumPercentage())
                .description(request.getDescription())
                .termsConditions(request.getTermsConditions())
                .isActive(true)
                .createdBy(createdBy)
                .build();

        policy = policyRepository.save(policy);
        return mapToPolicyResponse(policy);
    }

    /**
     * Update existing policy
     */
    @Transactional
    public PolicyResponse updatePolicy(Long policyId, PolicyRequest request) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new ResourceNotFoundException("Policy not found"));

        policy.setPolicyName(request.getPolicyName());
        policy.setCropType(request.getCropType());
        policy.setCoverageAmount(request.getCoverageAmount());
        policy.setPremiumPercentage(request.getPremiumPercentage());
        policy.setDescription(request.getDescription());
        policy.setTermsConditions(request.getTermsConditions());

        policy = policyRepository.save(policy);
        return mapToPolicyResponse(policy);
    }

    /**
     * Soft delete policy (deactivate)
     */
    @Transactional
    public void deactivatePolicy(Long policyId) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new ResourceNotFoundException("Policy not found"));
        
        policy.setIsActive(false);
        policyRepository.save(policy);
    }

    /**
     * Activate policy
     */
    @Transactional
    public void activatePolicy(Long policyId) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new ResourceNotFoundException("Policy not found"));
        
        policy.setIsActive(true);
        policyRepository.save(policy);
    }

    /**
     * Search policies by crop type
     */
    public List<PolicyResponse> searchByCropType(String cropType) {
        List<Policy> policies = policyRepository.findByCropType(cropType);
        return policies.stream()
                .map(this::mapToPolicyResponse)
                .collect(Collectors.toList());
    }

    private PolicyResponse mapToPolicyResponse(Policy policy) {
        return PolicyResponse.builder()
                .policyId(policy.getPolicyId())
                .policyCode(policy.getPolicyCode())
                .policyName(policy.getPolicyName())
                .cropType(policy.getCropType())
                .coverageAmount(policy.getCoverageAmount())
                .premiumPercentage(policy.getPremiumPercentage())
                .description(policy.getDescription())
                .isActive(policy.getIsActive())
                .build();
    }
}
