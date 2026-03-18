package org.example.crop_d.repository;

import org.example.crop_d.entity.Installment;
import org.example.crop_d.entity.PolicySubscription;
import org.example.crop_d.enums.InstallmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Installment Repository
 * Data access layer for Installment entity
 */
@Repository
public interface InstallmentRepository extends JpaRepository<Installment, Long> {
    
    List<Installment> findBySubscriptionOrderByInstallmentNumber(PolicySubscription subscription);
    
    List<Installment> findBySubscriptionAndStatus(PolicySubscription subscription, InstallmentStatus status);
    
    @Query("SELECT i FROM Installment i WHERE i.subscription = :subscription AND i.status = 'PENDING' ORDER BY i.installmentNumber ASC")
    Optional<Installment> findNextPendingInstallment(@Param("subscription") PolicySubscription subscription);
    
    @Query("SELECT COUNT(i) FROM Installment i WHERE i.subscription = :subscription AND i.status = 'PAID'")
    Long countPaidInstallments(@Param("subscription") PolicySubscription subscription);
    
    @Query("SELECT SUM(i.amount) FROM Installment i WHERE i.subscription = :subscription AND i.status = 'PAID'")
    java.math.BigDecimal sumPaidAmount(@Param("subscription") PolicySubscription subscription);
    
    List<Installment> findByDueDateBeforeAndStatus(LocalDate date, InstallmentStatus status);
}