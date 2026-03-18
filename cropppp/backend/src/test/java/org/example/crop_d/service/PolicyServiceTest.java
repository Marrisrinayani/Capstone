package org.example.crop_d.service;

import org.example.crop_d.dto.common.PageResponse;
import org.example.crop_d.dto.policy.PolicyRequest;
import org.example.crop_d.dto.policy.PolicyResponse;
import org.example.crop_d.entity.Policy;
import org.example.crop_d.entity.User;
import org.example.crop_d.exception.ResourceNotFoundException;
import org.example.crop_d.repository.PolicyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PolicyServiceTest {

    @Mock
    private PolicyRepository policyRepository;

    @InjectMocks
    private PolicyService policyService;

    @Test
    void testGetAllActivePolicies() {
        Policy policy = Policy.builder().policyId(1L).policyName("Active Policy").isActive(true).build();
        when(policyRepository.findByIsActive(true)).thenReturn(List.of(policy));

        List<PolicyResponse> res = policyService.getAllActivePolicies();
        assertThat(res).hasSize(1);
        assertThat(res.get(0).getPolicyName()).isEqualTo("Active Policy");
    }

    @Test
    void testGetAllPolicies() {
        Policy policy1 = Policy.builder().policyId(1L).isActive(true).build();
        Policy policy2 = Policy.builder().policyId(2L).isActive(false).build();
        when(policyRepository.findAll()).thenReturn(List.of(policy1, policy2));

        List<PolicyResponse> res = policyService.getAllPolicies();
        assertThat(res).hasSize(2);
    }

    @Test
    void testGetPoliciesPaginated() {
        Policy policy = Policy.builder().policyId(1L).policyName("Paged Policy").build();
        Page<Policy> page = new PageImpl<>(List.of(policy));
        
        when(policyRepository.findAll(any(Pageable.class))).thenReturn(page);

        PageResponse<PolicyResponse> res = policyService.getPoliciesPaginated(0, 10);
        
        assertThat(res.getContent()).hasSize(1);
        assertThat(res.getTotalElements()).isEqualTo(1);
        assertThat(res.getCurrentPage()).isEqualTo(0);
    }

    @Test
    void testGetPolicyById_Success() {
        Policy policy = Policy.builder().policyId(1L).policyCode("PC1").build();
        when(policyRepository.findById(1L)).thenReturn(Optional.of(policy));

        PolicyResponse res = policyService.getPolicyById(1L);
        assertThat(res).isNotNull();
        assertThat(res.getPolicyCode()).isEqualTo("PC1");
    }

    @Test
    void testGetPolicyById_NotFound() {
        when(policyRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> policyService.getPolicyById(99L));
    }

    @Test
    void testCreatePolicy_Success() {
        PolicyRequest req = new PolicyRequest();
        req.setPolicyCode("NEW_POL");
        req.setPolicyName("New Policy");

        User admin = User.builder().userId(1L).build();

        when(policyRepository.findByPolicyCode("NEW_POL")).thenReturn(Optional.empty());
        
        Policy savedPolicy = Policy.builder().policyId(10L).policyCode("NEW_POL").build();
        when(policyRepository.save(any(Policy.class))).thenReturn(savedPolicy);

        PolicyResponse res = policyService.createPolicy(req, admin);
        assertThat(res).isNotNull();
        assertThat(res.getPolicyId()).isEqualTo(10L);
    }

    @Test
    void testCreatePolicy_CodeExists() {
        PolicyRequest req = new PolicyRequest();
        req.setPolicyCode("EXISTING");

        when(policyRepository.findByPolicyCode("EXISTING")).thenReturn(Optional.of(new Policy()));

        assertThrows(IllegalArgumentException.class, () -> policyService.createPolicy(req, new User()));
    }

    @Test
    void testUpdatePolicy_Success() {
        PolicyRequest req = new PolicyRequest();
        req.setPolicyName("Updated Name");

        Policy existing = Policy.builder().policyId(10L).policyName("Old Name").build();
        when(policyRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(policyRepository.save(any(Policy.class))).thenReturn(existing); // Existing is updated inline

        PolicyResponse res = policyService.updatePolicy(10L, req);
        assertThat(res.getPolicyName()).isEqualTo("Updated Name");
    }

    @Test
    void testTogglePolicyStatus() {
        Policy existing = Policy.builder().policyId(1L).isActive(false).build();
        when(policyRepository.findById(1L)).thenReturn(Optional.of(existing));

        policyService.activatePolicy(1L);
        assertThat(existing.getIsActive()).isTrue();
        verify(policyRepository).save(existing);

        policyService.deactivatePolicy(1L);
        assertThat(existing.getIsActive()).isFalse();
        verify(policyRepository, times(2)).save(existing);
    }
}
