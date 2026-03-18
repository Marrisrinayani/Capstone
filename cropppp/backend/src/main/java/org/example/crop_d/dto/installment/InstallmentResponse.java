package org.example.crop_d.dto.installment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstallmentResponse {
    private Long installmentId;
    private Long subscriptionId;
    private Integer installmentNumber;
    private BigDecimal amount;
    private LocalDate dueDate;
    private String status;
    private LocalDateTime paymentDate;
    private String paymentReference;
    private boolean canPay;
    private boolean isOverdue;
}