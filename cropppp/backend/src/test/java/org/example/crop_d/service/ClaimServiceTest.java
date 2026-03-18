package org.example.crop_d.service;

import org.example.crop_d.dto.claim.ClaimFileRequest;
import org.example.crop_d.dto.claim.ClaimResponse;
import org.example.crop_d.entity.*;
import org.example.crop_d.enums.*;
import org.example.crop_d.exception.InvalidClaimException;
import org.example.crop_d.exception.UnauthorizedAccessException;
import org.example.crop_d.repository.ClaimDocumentRepository;
import org.example.crop_d.repository.ClaimRepository;
import org.example.crop_d.repository.PolicySubscriptionRepository;
import org.example.crop_d.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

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
class ClaimServiceTest {

    @Mock
    private ClaimRepository claimRepository;

    @Mock
    private PolicySubscriptionRepository subscriptionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ClaimDocumentRepository documentRepository;

    @Mock
    private FileUploadService fileUploadService;

    @InjectMocks
    private ClaimService claimService;

    @Test
    void testFileClaim_Success() {
        ClaimFileRequest req = new ClaimFileRequest();
        req.setSubscriptionId(10L);
        req.setClaimAmount(BigDecimal.valueOf(500));
        req.setDamageDate(LocalDate.now());
        req.setDamageType(DamageType.FLOOD);

        User farmer = User.builder().userId(1L).role(UserRole.FARMER).build();
        User agent = User.builder().userId(2L).role(UserRole.AGENT).status(UserStatus.ACTIVE).build();
        Policy policy = Policy.builder().coverageAmount(BigDecimal.valueOf(1000)).build();
        
        PolicySubscription sub = PolicySubscription.builder()
                .subscriptionId(10L)
                .farmer(farmer).agent(agent).policy(policy)
                .status(SubscriptionStatus.ACTIVE)
                .premiumPaid(BigDecimal.valueOf(100))
                .startDate(LocalDate.now().minusDays(10))
                .endDate(LocalDate.now().plusMonths(6))
                .build();

        // Initiator is agent
        when(userRepository.findById(2L)).thenReturn(Optional.of(agent));
        when(subscriptionRepository.findById(10L)).thenReturn(Optional.of(sub));

        Claim savedClaim = Claim.builder()
                .claimId(100L)
                .claimNumber("CLM-123")
                .subscription(sub).farmer(farmer).filedByAgent(agent)
                .claimAmount(BigDecimal.valueOf(500))
                .damageType(DamageType.FLOOD)
                .status(ClaimStatus.PENDING)
                .build();

        when(claimRepository.save(any(Claim.class))).thenReturn(savedClaim);
        when(documentRepository.findByClaimClaimIdOrderByUploadedAtDesc(100L)).thenReturn(Collections.emptyList());

        ClaimResponse res = claimService.fileClaim(req, 2L);

        assertThat(res).isNotNull();
        assertThat(res.getClaimId()).isEqualTo(100L);
        verify(claimRepository).save(any(Claim.class));
    }

    @Test
    void testFileClaim_NoPremiumPaid() {
        ClaimFileRequest req = new ClaimFileRequest();
        req.setSubscriptionId(10L);

        User agent = User.builder().userId(2L).role(UserRole.AGENT).status(UserStatus.ACTIVE).build();
        PolicySubscription sub = PolicySubscription.builder()
                .subscriptionId(10L)
                .status(SubscriptionStatus.ACTIVE)
                .premiumPaid(BigDecimal.ZERO)
                .build();

        when(userRepository.findById(2L)).thenReturn(Optional.of(agent));
        when(subscriptionRepository.findById(10L)).thenReturn(Optional.of(sub));

        assertThrows(InvalidClaimException.class, () -> claimService.fileClaim(req, 2L));
    }

    @Test
    void testFileClaim_DamageOutsidePeriod() {
        ClaimFileRequest req = new ClaimFileRequest();
        req.setSubscriptionId(10L);
        req.setDamageDate(LocalDate.now().minusDays(20)); // Before start date

        User agent = User.builder().userId(2L).role(UserRole.AGENT).status(UserStatus.ACTIVE).build();
        PolicySubscription sub = PolicySubscription.builder()
                .subscriptionId(10L)
                .status(SubscriptionStatus.ACTIVE)
                .premiumPaid(BigDecimal.valueOf(100))
                .startDate(LocalDate.now().minusDays(10))
                .endDate(LocalDate.now().plusYears(1))
                .build();

        when(userRepository.findById(2L)).thenReturn(Optional.of(agent));
        when(subscriptionRepository.findById(10L)).thenReturn(Optional.of(sub));

        assertThrows(InvalidClaimException.class, () -> claimService.fileClaim(req, 2L));
    }

    @Test
    void testFileClaim_AmountExceedsCoverage() {
        ClaimFileRequest req = new ClaimFileRequest();
        req.setSubscriptionId(10L);
        req.setClaimAmount(BigDecimal.valueOf(2000));
        req.setDamageDate(LocalDate.now());

        User agent = User.builder().userId(2L).role(UserRole.AGENT).status(UserStatus.ACTIVE).build();
        Policy policy = Policy.builder().coverageAmount(BigDecimal.valueOf(1000)).build();
        PolicySubscription sub = PolicySubscription.builder()
                .subscriptionId(10L)
                .status(SubscriptionStatus.ACTIVE)
                .premiumPaid(BigDecimal.valueOf(100))
                .startDate(LocalDate.now().minusDays(10))
                .endDate(LocalDate.now().plusYears(1))
                .policy(policy)
                .build();

        when(userRepository.findById(2L)).thenReturn(Optional.of(agent));
        when(subscriptionRepository.findById(10L)).thenReturn(Optional.of(sub));

        assertThrows(InvalidClaimException.class, () -> claimService.fileClaim(req, 2L));
    }
}
