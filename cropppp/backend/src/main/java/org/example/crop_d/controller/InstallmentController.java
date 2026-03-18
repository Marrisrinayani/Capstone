package org.example.crop_d.controller;

import lombok.RequiredArgsConstructor;
import org.example.crop_d.dto.installment.InstallmentResponse;
import org.example.crop_d.dto.installment.PaymentRequest;
import org.example.crop_d.entity.PolicySubscription;
import org.example.crop_d.exception.ResourceNotFoundException;
import org.example.crop_d.repository.PolicySubscriptionRepository;
import org.example.crop_d.service.InstallmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing installments
 */
@RestController
@RequestMapping("/api/v1/installments")
@RequiredArgsConstructor
@CrossOrigin(
    origins = {"http://localhost:4200"}, 
    allowCredentials = "true",
    allowedHeaders = {"*"},
    methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS}
)
public class InstallmentController {

    private final InstallmentService installmentService;
    private final PolicySubscriptionRepository subscriptionRepository;

    @GetMapping("/debug/count")
    public ResponseEntity<String> getInstallmentCount() {
        long count = installmentService.getTotalInstallmentCount();
        return ResponseEntity.ok("Total installments in database: " + count);
    }

    @GetMapping("/debug/all")
    public ResponseEntity<String> getAllInstallments() {
        long count = installmentService.getTotalInstallmentCount();
        StringBuilder result = new StringBuilder();
        result.append("Total installments in database: ").append(count).append("\n\n");
        
        // Get first few installments for debugging
        List<InstallmentResponse> allInstallments = installmentService.getAllInstallments();
        for (InstallmentResponse inst : allInstallments.subList(0, Math.min(10, allInstallments.size()))) {
            result.append("ID: ").append(inst.getInstallmentId())
                  .append(", Sub: ").append(inst.getSubscriptionId())
                  .append(", #").append(inst.getInstallmentNumber())
                  .append(", Amount: ").append(inst.getAmount())
                  .append(", Due: ").append(inst.getDueDate())
                  .append(", Status: ").append(inst.getStatus())
                  .append("\n");
        }
        
        return ResponseEntity.ok(result.toString());
    }

    @GetMapping("/debug/subscription/{subscriptionId}")
    public ResponseEntity<String> getInstallmentsDebug(@PathVariable Long subscriptionId) {
        try {
            List<InstallmentResponse> installments = installmentService.getSubscriptionInstallments(subscriptionId);
            StringBuilder result = new StringBuilder();
            result.append("Installments for subscription ").append(subscriptionId).append(":\n");
            result.append("Count: ").append(installments.size()).append("\n\n");
            
            for (InstallmentResponse inst : installments) {
                result.append("ID: ").append(inst.getInstallmentId())
                      .append(", #").append(inst.getInstallmentNumber())
                      .append(", Amount: ").append(inst.getAmount())
                      .append(", Due: ").append(inst.getDueDate())
                      .append(", Status: ").append(inst.getStatus())
                      .append("\n");
            }
            
            return ResponseEntity.ok(result.toString());
        } catch (Exception e) {
            return ResponseEntity.ok("Error: " + e.getMessage());
        }
    }

    @GetMapping("/debug/regenerate/{subscriptionId}")
    public ResponseEntity<String> regenerateInstallments(@PathVariable Long subscriptionId) {
        try {
            PolicySubscription subscription = subscriptionRepository.findById(subscriptionId)
                    .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));
            
            installmentService.regenerateInstallments(subscription);
            
            return ResponseEntity.ok("Installments regenerated successfully for subscription " + subscriptionId);
        } catch (Exception e) {
            return ResponseEntity.ok("Error regenerating installments: " + e.getMessage());
        }
    }

    @GetMapping("/debug/regenerate-all")
    public ResponseEntity<String> regenerateAllInstallments() {
        try {
            List<PolicySubscription> subscriptions = subscriptionRepository.findAll();
            int count = 0;
            
            for (PolicySubscription subscription : subscriptions) {
                if (subscription.getNumberOfInstallments() > 1) {
                    installmentService.regenerateInstallments(subscription);
                    count++;
                }
            }
            
            return ResponseEntity.ok("Regenerated installments for " + count + " subscriptions");
        } catch (Exception e) {
            return ResponseEntity.ok("Error regenerating installments: " + e.getMessage());
        }
    }

    @GetMapping("/subscription/{subscriptionId}")
    @PreAuthorize("hasAnyRole('FARMER', 'AGENT', 'ADMIN')")
    public ResponseEntity<List<InstallmentResponse>> getInstallments(@PathVariable Long subscriptionId) {
        return ResponseEntity.ok(installmentService.getSubscriptionInstallments(subscriptionId));
    }

    @PostMapping("/{installmentId}/pay")
    @PreAuthorize("hasAnyRole('FARMER', 'AGENT')")
    public ResponseEntity<InstallmentResponse> payInstallment(
            @PathVariable Long installmentId,
            @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(installmentService.payInstallment(installmentId, request));
    }
}
