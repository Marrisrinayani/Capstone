package org.example.crop_d.service;

import lombok.RequiredArgsConstructor;
import org.example.crop_d.dto.claim.ClaimDocumentResponse;
import org.example.crop_d.dto.claim.ClaimFileRequest;
import org.example.crop_d.dto.claim.ClaimResponse;
import org.example.crop_d.dto.claim.ClaimReviewRequest;
import org.example.crop_d.entity.*;
import org.example.crop_d.enums.*;
import org.example.crop_d.exception.*;
import org.example.crop_d.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Claim Service
 * Handles claim filing by agents and review by claim officers
 */
@Service
@RequiredArgsConstructor
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final PolicySubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final ClaimDocumentRepository claimDocumentRepository;
    private final FileUploadService fileUploadService;
    private final NotificationService notificationService;

    /**
     * File claim (by agent for farmer)
     */
    /**
     * File a claim with document uploads
     */
    @Transactional
    public ClaimResponse fileClaimWithDocuments(ClaimFileRequest request, Long initiatorId, 
                                               List<MultipartFile> documents, List<DocumentType> documentTypes) {
        // First file the claim
        ClaimResponse claimResponse = fileClaim(request, initiatorId);
        
        // Then upload documents if provided
        if (documents != null && !documents.isEmpty()) {
            uploadClaimDocuments(claimResponse.getClaimId(), documents, documentTypes, initiatorId);
            
            // Refresh claim response with documents
            claimResponse = getClaimById(claimResponse.getClaimId());
        }
        
        return claimResponse;
    }

    /**
     * Upload documents for an existing claim
     */
    @Transactional
    public List<ClaimDocumentResponse> uploadClaimDocuments(Long claimId, List<MultipartFile> files, 
                                                           List<DocumentType> documentTypes, Long uploaderId) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found"));
        
        User uploader = userRepository.findById(uploaderId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        List<ClaimDocumentResponse> uploadedDocuments = new ArrayList<>();
        
        for (int i = 0; i < files.size(); i++) {
            MultipartFile file = files.get(i);
            DocumentType docType = (documentTypes != null && i < documentTypes.size()) 
                ? documentTypes.get(i) : DocumentType.OTHER;
            
            try {
                // Upload file
                String documentUrl = fileUploadService.uploadClaimDocument(file, claimId);
                
                // Save document record
                ClaimDocument document = ClaimDocument.builder()
                        .claim(claim)
                        .documentType(docType)
                        .documentName(file.getOriginalFilename())
                        .documentUrl(documentUrl)
                        .fileSize(file.getSize())
                        .uploadedBy(uploader)
                        .build();
                
                document = claimDocumentRepository.save(document);
                uploadedDocuments.add(mapToClaimDocumentResponse(document));
                
            } catch (IOException e) {
                throw new RuntimeException("Failed to upload document: " + file.getOriginalFilename(), e);
            }
        }
        
        return uploadedDocuments;
    }

    /**
     * File a claim (original method)
     */
    @Transactional
    public ClaimResponse fileClaim(ClaimFileRequest request, Long initiatorId) {
        User initiator = userRepository.findById(initiatorId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        PolicySubscription subscription = subscriptionRepository.findById(request.getSubscriptionId())
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));

        User agent;

        if (initiator.getRole() == UserRole.FARMER) {
            if (!subscription.getFarmer().getUserId().equals(initiatorId)) {
                throw new UnauthorizedAccessException("Farmers can only file claims for their own subscriptions");
            }
            agent = initiator.getFarmerProfile() != null ? initiator.getFarmerProfile().getAgent() : null;
            if (agent == null) {
                agent = subscription.getAgent();
            }
        } else if (initiator.getRole() == UserRole.AGENT) {
            if (initiator.getStatus() != UserStatus.ACTIVE) {
                throw new AgentNotApprovedException("Agent is not approved to file claims");
            }
            agent = initiator;
        } else {
            throw new AgentNotApprovedException("Only agents and farmers can file claims");
        }

        if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new SubscriptionExpiredException("Subscription is not active");
        }

        // Validate that premium has been paid
        if (subscription.getPremiumPaid() == null || subscription.getPremiumPaid().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidClaimException("Claims can only be filed after paying at least one premium installment");
        }

        // Validate claim date is within subscription period
        if (request.getDamageDate().isBefore(subscription.getStartDate()) ||
                request.getDamageDate().isAfter(subscription.getEndDate())) {
            throw new InvalidClaimException("Damage date must be within subscription period");
        }

        // Validate claim amount is positive
        if (request.getClaimAmount() == null || request.getClaimAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidClaimException("Claim amount must be greater than zero");
        }

        // Validate claim amount doesn't exceed coverage
        if (request.getClaimAmount().compareTo(subscription.getPolicy().getCoverageAmount()) > 0) {
            throw new InvalidClaimException("Claim amount (₹" + request.getClaimAmount() +
                    ") exceeds policy coverage (₹" + subscription.getPolicy().getCoverageAmount() + ")");
        }

        String claimNumber = generateClaimNumber();

        Claim claim = Claim.builder()
                .claimNumber(claimNumber)
                .subscription(subscription)
                .farmer(subscription.getFarmer())
                .filedByAgent(agent)
                .claimAmount(request.getClaimAmount())
                .damageType(request.getDamageType())
                .damageDescription(request.getDamageDescription())
                .damageDate(request.getDamageDate())
                .incidentLocation(request.getIncidentLocation())
                .status(ClaimStatus.PENDING)
                .build();

        claim = claimRepository.save(claim);

        // Create notification for the agent
        if (claim.getFiledByAgent() != null) {
            notificationService.createNotification(
                claim.getFiledByAgent(),
                subscription.getFarmer().getFullName() + " filed a claim for " + subscription.getPolicy().getPolicyName(),
                "CLAIM",
                claim.getClaimId().toString()
            );
        }

        return mapToClaimResponse(claim);
    }

    /**
     * Get claim by ID
     */
    public ClaimResponse getClaimById(Long claimId) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found"));
        return mapToClaimResponse(claim);
    }

    /**
     * Get pending claims (context-aware: filtered for officers, all for admin)
     */
    public List<ClaimResponse> getPendingClaims(Long consumerId) {
        User user = userRepository.findById(consumerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<Claim> claims;
        if (user.getRole() == UserRole.CLAIM_OFFICER) {
            // Show only claims assigned to THIS officer
            claims = claimRepository.findByAssignedOfficerAndStatus(user, ClaimStatus.PENDING);
        } else if (user.getRole() == UserRole.ADMIN) {
            // Admins can see all pending claims
            claims = claimRepository.findByStatus(ClaimStatus.PENDING);
        } else {
            claims = claimRepository.findByStatus(ClaimStatus.PENDING);
        }

        return claims.stream()
                .map(this::mapToClaimResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get claims by status (context-aware: filtered for officers, all for admin)
     */
    public List<ClaimResponse> getClaimsByStatus(ClaimStatus status, Long consumerId) {
        User user = userRepository.findById(consumerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<Claim> claims;
        if (user.getRole() == UserRole.CLAIM_OFFICER) {
            if (status == null) {
                claims = claimRepository.findByAssignedOfficer(user);
            } else {
                claims = claimRepository.findByAssignedOfficerAndStatus(user, status);
            }
        } else {
            if (status == null) {
                claims = claimRepository.findAll();
            } else {
                claims = claimRepository.findByStatus(status);
            }
        }

        return claims.stream()
                .map(this::mapToClaimResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get farmer's claims
     */
    public List<ClaimResponse> getFarmerClaims(Long farmerId) {
        User farmer = userRepository.findById(farmerId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found"));

        List<Claim> claims = claimRepository.findByFarmer(farmer);

        return claims.stream()
                .map(this::mapToClaimResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get agent's claims
     */
    public List<ClaimResponse> getAgentClaims(Long agentId) {
        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found"));

        List<Claim> claims = claimRepository.findByFiledByAgent(agent);

        return claims.stream()
                .map(this::mapToClaimResponse)
                .collect(Collectors.toList());
    }

    /**
     * Review claim (by claim officer)
     */
    @Transactional
    public ClaimResponse reviewClaim(Long claimId, ClaimReviewRequest request, Long officerId) {
        User officer = userRepository.findById(officerId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim officer not found"));

        if (officer.getRole() != UserRole.CLAIM_OFFICER) {
            throw new UnauthorizedAccessException("Only claim officers can review claims");
        }

        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found"));

        if (claim.getStatus() != ClaimStatus.PENDING) {
            throw new InvalidClaimException("Claim is not in pending status");
        }

        claim.setReviewedBy(officer);
        claim.setReviewedDate(LocalDateTime.now());
        claim.setReviewNotes(request.getReviewNotes());
        claim.setStatus(ClaimStatus.UNDER_REVIEW);

        claim = claimRepository.save(claim);

        // Notify agent about the review
        if (claim.getFiledByAgent() != null) {
            notificationService.createNotification(
                claim.getFiledByAgent(),
                "Claim " + claim.getClaimNumber() + " for " + claim.getFarmer().getFullName() + " is now under review",
                "CLAIM",
                claim.getClaimId().toString()
            );
        }

        return mapToClaimResponse(claim);
    }

    /**
     * Approve claim (by claim officer)
     */
    @Transactional
    public ClaimResponse approveClaim(Long claimId, ClaimReviewRequest request, Long officerId) {
        User officer = userRepository.findById(officerId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim officer not found"));

        if (officer.getRole() != UserRole.CLAIM_OFFICER) {
            throw new UnauthorizedAccessException("Only claim officers can approve claims");
        }

        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found"));

        if (claim.getStatus() == ClaimStatus.APPROVED || claim.getStatus() == ClaimStatus.REJECTED) {
            throw new InvalidClaimException("Claim has already been processed");
        }

        // Validate approved amount
        if (request.getApprovedAmount() != null) {
            // Approved amount cannot be negative
            if (request.getApprovedAmount().compareTo(BigDecimal.ZERO) < 0) {
                throw new InvalidClaimException("Approved amount cannot be negative");
            }

            // Approved amount cannot exceed the original claim amount
            if (request.getApprovedAmount().compareTo(claim.getClaimAmount()) > 0) {
                throw new InvalidClaimException(
                        "Approved amount cannot exceed the original claim amount of ₹" + claim.getClaimAmount());
            }

            // Approved amount cannot exceed the policy coverage
            if (request.getApprovedAmount().compareTo(claim.getSubscription().getPolicy().getCoverageAmount()) > 0) {
                throw new InvalidClaimException("Approved amount cannot exceed policy coverage of ₹" +
                        claim.getSubscription().getPolicy().getCoverageAmount());
            }
        }

        claim.setReviewedBy(officer);
        claim.setReviewedDate(LocalDateTime.now());
        claim.setReviewNotes(request.getReviewNotes());
        claim.setApprovedAmount(
                request.getApprovedAmount() != null ? request.getApprovedAmount() : claim.getClaimAmount());
        claim.setStatus(ClaimStatus.APPROVED);
        claim.setPaymentDate(LocalDate.now());

        claim = claimRepository.save(claim);

        // Notify agent about the approval
        if (claim.getFiledByAgent() != null) {
            notificationService.createNotification(
                claim.getFiledByAgent(),
                "Claim " + claim.getClaimNumber() + " for " + claim.getFarmer().getFullName() + " has been APPROVED",
                "CLAIM",
                claim.getClaimId().toString()
            );
        }

        return mapToClaimResponse(claim);
    }

    /**
     * Reject claim (by claim officer)
     */
    @Transactional
    public ClaimResponse rejectClaim(Long claimId, ClaimReviewRequest request, Long officerId) {
        User officer = userRepository.findById(officerId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim officer not found"));

        if (officer.getRole() != UserRole.CLAIM_OFFICER) {
            throw new UnauthorizedAccessException("Only claim officers can reject claims");
        }

        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found"));

        if (claim.getStatus() == ClaimStatus.APPROVED || claim.getStatus() == ClaimStatus.REJECTED) {
            throw new InvalidClaimException("Claim has already been processed");
        }

        claim.setReviewedBy(officer);
        claim.setReviewedDate(LocalDateTime.now());
        claim.setRejectionReason(request.getRejectionReason());
        claim.setStatus(ClaimStatus.REJECTED);

        claim = claimRepository.save(claim);

        // Notify agent about the rejection
        if (claim.getFiledByAgent() != null) {
            notificationService.createNotification(
                claim.getFiledByAgent(),
                "Claim " + claim.getClaimNumber() + " for " + claim.getFarmer().getFullName() + " has been REJECTED",
                "CLAIM",
                claim.getClaimId().toString()
            );
        }

        return mapToClaimResponse(claim);
    }

    /**
     * Assign claim to a specific officer (by admin)
     */
    @Transactional
    public ClaimResponse assignClaim(Long claimId, Long officerId, Long adminId) {
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found"));

        if (admin.getRole() != UserRole.ADMIN) {
            throw new UnauthorizedAccessException("Only admins can assign claims");
        }

        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found"));

        User officer = userRepository.findById(officerId)
                .orElseThrow(() -> new ResourceNotFoundException("Officer not found"));

        if (officer.getRole() != UserRole.CLAIM_OFFICER) {
            throw new UnauthorizedAccessException("Assigned user must be a claim officer");
        }

        claim.setAssignedOfficer(officer);
        claim = claimRepository.save(claim);

        return mapToClaimResponse(claim);
    }

    private String generateClaimNumber() {
        return "CLM-" + LocalDate.now().getYear() + "-" +
                UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private ClaimResponse mapToClaimResponse(Claim claim) {
        // Get documents for this claim
        List<ClaimDocumentResponse> documents = getClaimDocuments(claim.getClaimId());
        
        return ClaimResponse.builder()
                .claimId(claim.getClaimId())
                .claimNumber(claim.getClaimNumber())
                .subscriptionId(claim.getSubscription().getSubscriptionId())
                .farmerId(claim.getFarmer().getUserId())
                .farmerName(claim.getFarmer().getFullName())
                .filedByAgentId(claim.getFiledByAgent().getUserId())
                .filedByAgentName(claim.getFiledByAgent().getFullName())
                .policyName(claim.getSubscription().getPolicy().getPolicyName())
                .claimAmount(claim.getClaimAmount())
                .damageType(claim.getDamageType().name())
                .damageDescription(claim.getDamageDescription())
                .damageDate(claim.getDamageDate())
                .incidentLocation(claim.getIncidentLocation())
                .filedDate(claim.getFiledDate())
                .status(claim.getStatus().name())
                .reviewedBy(claim.getReviewedBy() != null ? claim.getReviewedBy().getFullName() : null)
                .reviewedDate(claim.getReviewedDate())
                .reviewNotes(claim.getReviewNotes())
                .rejectionReason(claim.getRejectionReason())
                .approvedAmount(claim.getApprovedAmount())
                .paymentDate(claim.getPaymentDate())
                .paymentReference(claim.getPaymentReference())
                .assignedOfficerId(claim.getAssignedOfficer() != null ? claim.getAssignedOfficer().getUserId() : null)
                .assignedOfficerName(
                        claim.getAssignedOfficer() != null ? claim.getAssignedOfficer().getFullName() : null)
                .documents(documents)
                .documentCount(documents.size())
                .build();
    }

    /**
     * Get documents for a claim
     */
    public List<ClaimDocumentResponse> getClaimDocuments(Long claimId) {
        List<ClaimDocument> documents = claimDocumentRepository.findByClaimClaimIdOrderByUploadedAtDesc(claimId);
        return documents.stream()
                .map(this::mapToClaimDocumentResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get a specific document by ID
     */
    public ClaimDocumentResponse getDocumentById(Long documentId) {
        ClaimDocument document = claimDocumentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
        return mapToClaimDocumentResponse(document);
    }

    /**
     * Map ClaimDocument to ClaimDocumentResponse
     */
    private ClaimDocumentResponse mapToClaimDocumentResponse(ClaimDocument document) {
        return ClaimDocumentResponse.builder()
                .documentId(document.getDocumentId())
                .claimId(document.getClaim().getClaimId())
                .documentType(document.getDocumentType())
                .documentName(document.getDocumentName())
                .documentUrl(document.getDocumentUrl())
                .fileSize(document.getFileSize())
                .uploadedByName(document.getUploadedBy().getFullName())
                .uploadedAt(document.getUploadedAt())
                .downloadUrl("/api/v1/claims/documents/" + document.getDocumentId() + "/download")
                .build();
    }
}
