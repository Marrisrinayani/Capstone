package org.example.crop_d.dto.policy;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InstallmentResponse {
    private Long installmentId;
    private Long subscriptionId;
    private Integer installmentNumber;
    private BigDecimal amount;
    private LocalDate startDate;
    private LocalDate dueDate;
    private String status;
    private java.time.LocalDateTime paymentDate;
    private String paymentReference;
}
