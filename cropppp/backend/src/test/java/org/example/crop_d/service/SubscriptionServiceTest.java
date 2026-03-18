package org.example.crop_d.service;

import org.example.crop_d.dto.policy.SubscriptionRequest;
import org.example.crop_d.dto.policy.SubscriptionResponse;
import org.example.crop_d.entity.*;
import org.example.crop_d.enums.InstallmentType;
import org.example.crop_d.enums.UserRole;
import org.example.crop_d.enums.UserStatus;
import org.example.crop_d.exception.AgentNotApprovedException;
import org.example.crop_d.exception.PolicyNotActiveException;
import org.example.crop_d.exception.ResourceNotFoundException;
import org.example.crop_d.repository.InstallmentRepository;
import org.example.crop_d.repository.PolicyRepository;
import org.example.crop_d.repository.PolicySubscriptionRepository;
import org.example.crop_d.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    @Mock
    private PolicySubscriptionRepository subscriptionRepository;
    
    @Mock
    private PolicyRepository policyRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private InstallmentRepository installmentRepository;

    @InjectMocks
    private SubscriptionService subscriptionService;

    @Test
    void testCreateSubscription_AsAgent_Success() {
        SubscriptionRequest req = new SubscriptionRequest();
        req.setFarmerId(2L);
        req.setPolicyId(3L);
        req.setLandArea(BigDecimal.valueOf(10));
        req.setStartDate(LocalDate.now());
        req.setEndDate(LocalDate.now().plusMonths(6));
        req.setNumberOfInstallments(2);
        req.setInstallmentType("MONTHLY");

        User agent = User.builder().userId(1L).role(UserRole.AGENT).status(UserStatus.ACTIVE).build();
        User farmer = User.builder().userId(2L).role(UserRole.FARMER).build();
        Policy policy = Policy.builder().policyId(3L).isActive(true).coverageAmount(BigDecimal.valueOf(1000)).premiumPercentage(BigDecimal.valueOf(5)).build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(userRepository.findById(2L)).thenReturn(Optional.of(farmer));
        when(policyRepository.findById(3L)).thenReturn(Optional.of(policy));

        PolicySubscription savedSub = PolicySubscription.builder()
                .subscriptionId(10L)
                .farmer(farmer).agent(agent).policy(policy)
                .numberOfInstallments(2)
                .totalPremium(BigDecimal.valueOf(500)) // 1000*10*0.05
                .build();
        when(subscriptionRepository.save(any(PolicySubscription.class))).thenReturn(savedSub);

        when(installmentRepository.save(any(Installment.class))).thenReturn(new Installment());
        when(installmentRepository.findBySubscriptionOrderByInstallmentNumber(savedSub)).thenReturn(Collections.emptyList());

        SubscriptionResponse res = subscriptionService.createSubscription(req, 1L);
        assertThat(res).isNotNull();
        verify(installmentRepository, times(2)).save(any(Installment.class));
    }

    @Test
    void testCreateSubscription_UnapprovedAgent() {
        SubscriptionRequest req = new SubscriptionRequest();
        User agent = User.builder().userId(1L).role(UserRole.AGENT).status(UserStatus.PENDING).build();
        
        when(userRepository.findById(1L)).thenReturn(Optional.of(agent));

        assertThrows(AgentNotApprovedException.class, () -> subscriptionService.createSubscription(req, 1L));
    }

    @Test
    void testCreateSubscription_PolicyInactive() {
        SubscriptionRequest req = new SubscriptionRequest();
        req.setFarmerId(2L);
        req.setPolicyId(3L);

        User agent = User.builder().userId(1L).role(UserRole.AGENT).status(UserStatus.ACTIVE).build();
        User farmer = User.builder().userId(2L).role(UserRole.FARMER).build();
        Policy policy = Policy.builder().policyId(3L).isActive(false).build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(userRepository.findById(2L)).thenReturn(Optional.of(farmer));
        when(policyRepository.findById(3L)).thenReturn(Optional.of(policy));

        assertThrows(PolicyNotActiveException.class, () -> subscriptionService.createSubscription(req, 1L));
    }

    @Test
    void testGetFarmerSubscriptions() {
        User farmer = User.builder().userId(2L).build();
        when(userRepository.findById(2L)).thenReturn(Optional.of(farmer));
        
        Policy policy = Policy.builder().build();
        PolicySubscription sub = PolicySubscription.builder().farmer(farmer).agent(new User()).policy(policy)
            .totalPremium(BigDecimal.TEN).build();
            
        when(subscriptionRepository.findByFarmer(farmer)).thenReturn(List.of(sub));
        when(installmentRepository.findBySubscriptionOrderByInstallmentNumber(sub)).thenReturn(Collections.emptyList());

        List<SubscriptionResponse> res = subscriptionService.getFarmerSubscriptions(2L);
        assertThat(res).hasSize(1);
    }
}
