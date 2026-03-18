package org.example.crop_d.service;

import org.example.crop_d.dto.installment.InstallmentResponse;
import org.example.crop_d.dto.installment.PaymentRequest;
import org.example.crop_d.entity.Installment;
import org.example.crop_d.entity.PolicySubscription;
import org.example.crop_d.enums.InstallmentStatus;
import org.example.crop_d.enums.PaymentStatus;
import org.example.crop_d.repository.InstallmentRepository;
import org.example.crop_d.repository.PolicySubscriptionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InstallmentServiceTest {

    @Mock
    private InstallmentRepository installmentRepository;

    @Mock
    private PolicySubscriptionRepository subscriptionRepository;

    @InjectMocks
    private InstallmentService installmentService;

    @Test
    void testGenerateInstallments() {
        PolicySubscription sub = PolicySubscription.builder()
                .subscriptionId(1L)
                .totalPremium(BigDecimal.valueOf(1000))
                .numberOfInstallments(4)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusMonths(4))
                .build();

        installmentService.generateInstallments(sub);

        verify(installmentRepository).saveAll(argThat(list -> ((List<?>) list).size() == 4));
    }

    @Test
    void testPayInstallment_Success() {
        PolicySubscription sub = PolicySubscription.builder().subscriptionId(1L).totalPremium(BigDecimal.valueOf(1000)).build();
        
        Installment i1 = Installment.builder()
                .installmentId(10L).subscription(sub).installmentNumber(1)
                .dueDate(LocalDate.now().plusDays(10))
                .status(InstallmentStatus.PENDING).build();

        when(installmentRepository.findById(10L)).thenReturn(Optional.of(i1));
        when(installmentRepository.save(any(Installment.class))).thenReturn(i1);
        when(installmentRepository.sumPaidAmount(sub)).thenReturn(BigDecimal.valueOf(250));

        PaymentRequest req = new PaymentRequest();
        req.setPaymentReference("TXN001");

        InstallmentResponse res = installmentService.payInstallment(10L, req);

        assertThat(res.getStatus()).isEqualTo("PAID");
        verify(subscriptionRepository).save(sub);
        assertThat(sub.getPaymentStatus()).isEqualTo(PaymentStatus.PARTIAL);
    }

    @Test
    void testPayInstallment_AlreadyPaid() {
        Installment i1 = Installment.builder()
                .status(InstallmentStatus.PAID).build();

        when(installmentRepository.findById(10L)).thenReturn(Optional.of(i1));

        assertThrows(IllegalStateException.class, () -> installmentService.payInstallment(10L, new PaymentRequest()));
    }

    @Test
    void testPayInstallment_PreviousNotPaid() {
        PolicySubscription sub = PolicySubscription.builder().subscriptionId(1L).build();
        
        Installment i1 = Installment.builder().subscription(sub).installmentNumber(1).dueDate(LocalDate.now().plusDays(10)).status(InstallmentStatus.PENDING).build();
        Installment i2 = Installment.builder().subscription(sub).installmentNumber(2).dueDate(LocalDate.now().plusDays(40)).status(InstallmentStatus.PENDING).build();

        when(installmentRepository.findById(20L)).thenReturn(Optional.of(i2));
        when(installmentRepository.findBySubscriptionOrderByInstallmentNumber(sub)).thenReturn(List.of(i1, i2));

        assertThrows(IllegalStateException.class, () -> installmentService.payInstallment(20L, new PaymentRequest()));
    }
}
