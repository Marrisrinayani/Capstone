package org.example.crop_d.entity;

import org.example.crop_d.enums.InstallmentStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class InstallmentTest {

    @Test
    void testInstallmentBuilderAndGetters() {
        PolicySubscription sub = PolicySubscription.builder().subscriptionId(1L).build();

        Installment installment = Installment.builder()
                .installmentId(5L)
                .subscription(sub)
                .installmentNumber(1)
                .amount(BigDecimal.valueOf(5000))
                .dueDate(LocalDate.of(2023, 10, 1))
                .status(InstallmentStatus.PAID)
                .paymentDate(LocalDateTime.of(2023, 9, 28, 10, 0))
                .paymentReference("TXN12345")
                .build();

        assertNotNull(installment);
        assertEquals(5L, installment.getInstallmentId());
        assertEquals(sub, installment.getSubscription());
        assertEquals(1, installment.getInstallmentNumber());
        assertEquals(0, BigDecimal.valueOf(5000).compareTo(installment.getAmount()));
        assertEquals(LocalDate.of(2023, 10, 1), installment.getDueDate());
        assertEquals(InstallmentStatus.PAID, installment.getStatus());
        assertEquals("TXN12345", installment.getPaymentReference());
    }

    @Test
    void testInstallmentDefaults() {
        Installment inst = Installment.builder().build();
        assertEquals(InstallmentStatus.PENDING, inst.getStatus());
    }
}
