package org.example.crop_d.controller;

import lombok.RequiredArgsConstructor;
import org.example.crop_d.dto.installment.InstallmentResponse;
import org.example.crop_d.service.InstallmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Debug controller for testing installments (no authentication required)
 */
@RestController
@RequestMapping("/debug")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
public class DebugController {

    private final InstallmentService installmentService;

    @GetMapping("/installments/count")
    public ResponseEntity<String> getInstallmentCount() {
        long count = installmentService.getTotalInstallmentCount();
        return ResponseEntity.ok("Total installments in database: " + count);
    }

    @GetMapping("/installments/all")
    public ResponseEntity<String> getAllInstallments() {
        long count = installmentService.getTotalInstallmentCount();
        StringBuilder result = new StringBuilder();
        result.append("Total installments in database: ").append(count).append("\n\n");
        
        // Get first few installments for debugging
        List<InstallmentResponse> allInstallments = installmentService.getAllInstallments();
        for (InstallmentResponse inst : allInstallments.subList(0, Math.min(15, allInstallments.size()))) {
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

    @GetMapping("/installments/subscription/{subscriptionId}")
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
}