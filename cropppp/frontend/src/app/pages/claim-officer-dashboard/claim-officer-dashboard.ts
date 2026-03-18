import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { ClaimService, ClaimResponse } from '../../services/claim.service';
import { AlertDialogService } from '../../services/alert-dialog.service';
import { NavbarComponent } from '../../components/navbar/navbar.component';
import { ClaimDocumentsComponent } from '../../components/claim-documents/claim-documents.component';
import { AlertDialogComponent } from '../../components/alert-dialog/alert-dialog.component';
import { LoadingService } from '../../services/loading.service';

@Component({
  selector: 'app-claim-officer-dashboard',
  imports: [CommonModule, ReactiveFormsModule, RouterModule, NavbarComponent, ClaimDocumentsComponent, AlertDialogComponent],
  templateUrl: './claim-officer-dashboard.html',
  styleUrl: './claim-officer-dashboard.css',
})
export class ClaimOfficerDashboard implements OnInit {
  errorMessage = signal('');
  successMessage = signal('');
  selectedClaim = signal<ClaimResponse | null>(null);
  showReviewModal = signal(false);

  pendingClaims = signal<ClaimResponse[]>([]);
  allClaims = signal<ClaimResponse[]>([]);

  // Search and filter
  searchQuery = signal('');
  filterStatus = signal('ALL');
  sortBy = signal('date');

  // Recent decisions
  recentDecisions = signal<ClaimResponse[]>([]);

  reviewForm: FormGroup;

  public authService = inject(AuthService);
  private claimService = inject(ClaimService);
  private alertDialog = inject(AlertDialogService);
  public loadingService = inject(LoadingService);
  private fb = inject(FormBuilder);

  constructor() {
    this.reviewForm = this.fb.group({
      reviewNotes: [''],
      rejectionReason: [''],
      approvedAmount: [0, Validators.min(0)]
    });
  }

  ngOnInit(): void {
    // Show global premium loading for 1.2 seconds on page load
    this.loadingService.show();
    setTimeout(() => {
      this.loadingService.hide();
    }, 1200);
    
    this.loadPendingClaims();
    this.loadAllClaims();
    this.loadRecentDecisions();
  }

  loadPendingClaims(): void {
    this.claimService.getPendingClaims().subscribe({
      next: (claims) => this.pendingClaims.set(claims),
      error: (err) => console.error('Error loading pending claims:', err)
    });
  }

  loadAllClaims(): void {
    this.claimService.getAllClaims().subscribe({
      next: (claims) => this.allClaims.set(claims),
      error: (err) => console.error('Error loading all claims:', err)
    });
  }

  loadRecentDecisions(): void {
    this.claimService.getAllClaims().subscribe({
      next: (claims) => {
        // Get recent approved/rejected claims (last 5)
        const decisions = claims
          .filter(c => c.status === 'APPROVED' || c.status === 'REJECTED' || c.status === 'PAID')
          .sort((a, b) => new Date(b.reviewedDate || b.filedDate).getTime() - new Date(a.reviewedDate || a.filedDate).getTime())
          .slice(0, 5);
        this.recentDecisions.set(decisions);
      },
      error: (err) => console.error('Error loading recent decisions:', err)
    });
  }

  viewClaim(claim: ClaimResponse): void {
    this.selectedClaim.set(claim);
    this.showReviewModal.set(true);
    this.reviewForm.patchValue({
      approvedAmount: claim.claimAmount
    });
  }

  closeModal(): void {
    this.showReviewModal.set(false);
    this.selectedClaim.set(null);
    this.reviewForm.reset();
    this.errorMessage.set('');
    this.successMessage.set('');
  }

  markUnderReview(): void {
    const claim = this.selectedClaim();
    if (!claim) return;

    this.loadingService.show();
    this.errorMessage.set('');

    const request = {
      reviewNotes: this.reviewForm.value.reviewNotes || 'Under review'
    };

    this.claimService.reviewClaim(claim.claimId, request).subscribe({
      next: () => {
        this.successMessage.set('Claim marked as under review');
        this.loadingService.hide();
        this.loadPendingClaims();
        this.loadAllClaims();
        this.loadRecentDecisions();
        setTimeout(() => this.closeModal(), 2000);
      },
      error: (err) => {
        this.errorMessage.set(err.error?.message || 'Failed to update claim');
        this.loadingService.hide();
      }
    });
  }

  async approveClaim(): Promise<void> {
    const claim = this.selectedClaim();
    if (!claim || this.reviewForm.get('approvedAmount')?.invalid) return;

    const confirmed = await this.alertDialog.warning(
      'Confirm Claim Approval',
      `Are you sure you want to approve this claim and process payment of ₹${this.reviewForm.value.approvedAmount?.toLocaleString()}?`
    );
    
    if (!confirmed) return;

    this.loadingService.show();
    this.errorMessage.set('');

    const request = {
      reviewNotes: this.reviewForm.value.reviewNotes || 'Claim approved',
      approvedAmount: this.reviewForm.value.approvedAmount
    };

    this.claimService.approveClaim(claim.claimId, request).subscribe({
      next: () => {
        this.successMessage.set('Claim approved successfully!');
        this.loadingService.hide();
        this.loadPendingClaims();
        this.loadAllClaims();
        this.loadRecentDecisions();
        setTimeout(() => this.closeModal(), 2000);
      },
      error: (err) => {
        this.errorMessage.set(err.error?.message || 'Failed to approve claim');
        this.loadingService.hide();
      }
    });
  }

  async rejectClaim(): Promise<void> {
    const claim = this.selectedClaim();
    if (!claim) return;

    const reason = this.reviewForm.value.rejectionReason;
    if (!reason) {
      this.errorMessage.set('Please provide a rejection reason');
      return;
    }

    const confirmed = await this.alertDialog.warning(
      'Confirm Claim Rejection',
      'Are you sure you want to reject this claim? This action cannot be undone.'
    );
    
    if (!confirmed) return;

    this.loadingService.show();
    this.errorMessage.set('');

    const request = {
      rejectionReason: reason
    };

    this.claimService.rejectClaim(claim.claimId, request).subscribe({
      next: () => {
        this.successMessage.set('Claim rejected');
        this.loadingService.hide();
        this.loadPendingClaims();
        this.loadAllClaims();
        this.loadRecentDecisions();
        setTimeout(() => this.closeModal(), 2000);
      },
      error: (err) => {
        this.errorMessage.set(err.error?.message || 'Failed to reject claim');
        this.loadingService.hide();
      }
    });
  }

  formatDate(dateStr: string): string {
    return new Date(dateStr).toLocaleDateString();
  }

  getStatusClass(status: string): string {
    const statusMap: { [key: string]: string } = {
      'PENDING': 'badge-pending',
      'UNDER_REVIEW': 'badge-review',
      'APPROVED': 'badge-approved',
      'REJECTED': 'badge-rejected',
      'PAID': 'badge-paid'
    };
    return statusMap[status] || 'badge-default';
  }

  // Statistics computed signals
  pendingCount = (): number => {
    return this.allClaims().filter(c => c.status === 'PENDING').length;
  };

  underReviewCount = (): number => {
    return this.allClaims().filter(c => c.status === 'UNDER_REVIEW').length;
  };

  approvedTodayCount = (): number => {
    const today = new Date().toDateString();
    return this.allClaims().filter(c =>
      c.status === 'APPROVED' && new Date(c.reviewedDate || '').toDateString() === today
    ).length;
  };

  rejectedTodayCount = (): number => {
    const today = new Date().toDateString();
    return this.allClaims().filter(c =>
      c.status === 'REJECTED' && new Date(c.reviewedDate || '').toDateString() === today
    ).length;
  };

  // Filtered claims based on search and filter
  filteredClaims = (): ClaimResponse[] => {
    let claims = this.allClaims();

    // Apply search filter
    if (this.searchQuery()) {
      const query = this.searchQuery().toLowerCase();
      claims = claims.filter(c =>
        c.claimNumber.toLowerCase().includes(query) ||
        c.farmerName.toLowerCase().includes(query) ||
        c.policyName.toLowerCase().includes(query)
      );
    }

    // Apply status filter
    if (this.filterStatus() !== 'ALL') {
      claims = claims.filter(c => c.status === this.filterStatus());
    }

    // Apply sorting
    if (this.sortBy() === 'date') {
      claims = [...claims].sort((a, b) =>
        new Date(b.filedDate).getTime() - new Date(a.filedDate).getTime()
      );
    } else if (this.sortBy() === 'amount') {
      claims = [...claims].sort((a, b) => b.claimAmount - a.claimAmount);
    }

    return claims;
  };

  // Quick action methods for table buttons
  async quickApprove(claim: ClaimResponse): Promise<void> {
    const confirmed = await this.alertDialog.warning(
      'Quick Approve Claim',
      `Are you sure you want to approve claim ${claim.claimNumber} for ₹${claim.claimAmount.toLocaleString()}?`
    );
    
    if (!confirmed) return;

    this.loadingService.show();
    const request = {
      reviewNotes: 'Quick approval from dashboard',
      approvedAmount: claim.claimAmount
    };

    this.claimService.approveClaim(claim.claimId, request).subscribe({
      next: () => {
        this.loadAllClaims();
        this.loadPendingClaims();
        this.loadRecentDecisions();
        this.loadingService.hide();
      },
      error: (err) => {
        console.error('Error approving claim:', err);
        this.loadingService.hide();
      }
    });
  }

  async quickReject(claim: ClaimResponse): Promise<void> {
    // For now, we'll use a simple reason. In a full implementation, 
    // you might want to create a custom dialog for entering the reason
    const confirmed = await this.alertDialog.warning(
      'Quick Reject Claim',
      `Are you sure you want to reject claim ${claim.claimNumber}? A standard rejection reason will be used.`
    );
    
    if (!confirmed) return;

    this.loadingService.show();
    const request = {
      rejectionReason: 'Quick rejection from dashboard - requires detailed review'
    };

    this.claimService.rejectClaim(claim.claimId, request).subscribe({
      next: () => {
        this.loadAllClaims();
        this.loadPendingClaims();
        this.loadRecentDecisions();
        this.loadingService.hide();
      },
      error: (err) => {
        console.error('Error rejecting claim:', err);
        this.loadingService.hide();
      }
    });
  }

  getDamagePercentage(claim: ClaimResponse): number {
    // Calculate damage percentage based on claim amount vs coverage
    // This is a simplified calculation
    return Math.min(Math.round((claim.claimAmount / 100000) * 100), 100);
  }

  getDocumentCount(claim: ClaimResponse): number {
    // Mock document count - in real app, this would come from backend
    return Math.floor(Math.random() * 5) + 1;
  }

  formatStatus(status: string): string {
    return status.replace('_', ' ');
  }

  // Today's Activity Methods
  getTodayReviewedCount(): number {
    const today = new Date().toDateString();
    return this.allClaims().filter(c =>
      (c.status === 'APPROVED' || c.status === 'REJECTED') &&
      new Date(c.reviewedDate || '').toDateString() === today
    ).length;
  }

  getAverageReviewTime(): number {
    // Mock calculation - in real app, this would track actual review times
    const reviewedClaims = this.allClaims().filter(c => c.status === 'APPROVED' || c.status === 'REJECTED');
    if (reviewedClaims.length === 0) return 0;

    // Simulate average review time between 4-8 minutes
    return Math.floor(Math.random() * 5) + 4;
  }

  // Risk Assessment Methods
  getClaimRiskLevel(claim: ClaimResponse): 'LOW' | 'MEDIUM' | 'HIGH' {
    const damagePercentage = this.getDamagePercentage(claim);
    const highRiskDamageTypes = ['STORM', 'FLOOD', 'HAILSTORM'];

    if (damagePercentage > 70 || highRiskDamageTypes.includes(claim.damageType)) {
      return 'HIGH';
    } else if (damagePercentage > 40 || claim.claimAmount > 25000) {
      return 'MEDIUM';
    }
    return 'LOW';
  }

  getRiskBadgeClass(riskLevel: string): string {
    const riskMap: { [key: string]: string } = {
      'LOW': 'risk-low',
      'MEDIUM': 'risk-medium',
      'HIGH': 'risk-high'
    };
    return riskMap[riskLevel] || 'risk-low';
  }

  // Analytics Data Methods
  getClaimsByStatus(): { status: string; count: number; color: string }[] {
    const statusCounts = this.allClaims().reduce((acc, claim) => {
      acc[claim.status] = (acc[claim.status] || 0) + 1;
      return acc;
    }, {} as { [key: string]: number });

    const statusColors: { [key: string]: string } = {
      'PENDING': '#f59e0b',
      'UNDER_REVIEW': '#3b82f6',
      'APPROVED': '#22c55e',
      'REJECTED': '#ef4444',
      'PAID': '#16a34a'
    };

    return Object.entries(statusCounts).map(([status, count]) => ({
      status: this.formatStatus(status),
      count,
      color: statusColors[status] || '#6b7280'
    }));
  }

  getClaimsByDamageType(): { type: string; count: number; color: string }[] {
    const typeCounts = this.allClaims().reduce((acc, claim) => {
      acc[claim.damageType] = (acc[claim.damageType] || 0) + 1;
      return acc;
    }, {} as { [key: string]: number });

    const typeColors: { [key: string]: string } = {
      'FLOOD': '#3b82f6',
      'DROUGHT': '#f59e0b',
      'PEST': '#ef4444',
      'STORM': '#8b5cf6',
      'HAILSTORM': '#06b6d4',
      'DISEASE': '#f97316'
    };

    return Object.entries(typeCounts).map(([type, count]) => ({
      type,
      count,
      color: typeColors[type] || '#6b7280'
    }));
  }

  getApprovalRate(): number {
    const totalClaims = this.allClaims().length;
    if (totalClaims === 0) return 0;

    const approvedClaims = this.allClaims().filter(c => c.status === 'APPROVED' || c.status === 'PAID').length;
    return Math.round((approvedClaims / totalClaims) * 100);
  }

  // ---- New SaaS Features ---- //

  getReviewQueue(): { high: number, medium: number, low: number } {
    const pending = this.allClaims().filter(c => c.status === 'PENDING' || c.status === 'UNDER_REVIEW');
    const high = pending.filter(c => this.getClaimRiskLevel(c) === 'HIGH').length;
    const medium = pending.filter(c => this.getClaimRiskLevel(c) === 'MEDIUM').length;
    const low = pending.filter(c => this.getClaimRiskLevel(c) === 'LOW').length;
    return { high, medium, low };
  }

  getClaimTimeline(claim: ClaimResponse): Array<{ label: string, date: string | null, done: boolean }> {
    const isReviewed = ['UNDER_REVIEW', 'APPROVED', 'REJECTED', 'PAID'].includes(claim.status);
    const isDecided = ['APPROVED', 'REJECTED', 'PAID'].includes(claim.status);
    return [
      { label: 'Farmer submitted claim', date: claim.filedDate, done: true },
      { label: 'Agent uploaded evidence', date: claim.filedDate, done: true },
      { label: 'System risk analysis', date: claim.filedDate, done: true },
      { label: 'Officer review', date: claim.reviewedDate || null, done: isReviewed },
      { label: 'Decision', date: claim.reviewedDate || null, done: isDecided },
    ];
  }

  getAIAssessment(claim: ClaimResponse): { damageType: string, confidence: number, estimatedLoss: number } {
    // Derived from existing backend fields — fully frontend computed
    const confidenceMap: { [k: string]: number } = {
      FLOOD: 88, DROUGHT: 82, STORM: 90, PEST: 75, DISEASE: 70, FIRE: 93, HAILSTORM: 85
    };
    const lossMap: { [k: string]: number } = {
      FLOOD: 45, DROUGHT: 30, STORM: 55, PEST: 20, DISEASE: 25, FIRE: 70, HAILSTORM: 40
    };
    const damageType = claim.damageType || 'UNKNOWN';
    return {
      damageType,
      confidence: confidenceMap[damageType] || 65,
      estimatedLoss: lossMap[damageType] || 30
    };
  }

  getDamageTypeStats(): { type: string, count: number, percentage: number, color: string }[] {
    const total = this.allClaims().length;
    const typeCounts = this.allClaims().reduce((acc, c) => {
      acc[c.damageType] = (acc[c.damageType] || 0) + 1;
      return acc;
    }, {} as { [k: string]: number });
    const colorMap: { [k: string]: string } = {
      FLOOD: '#3b82f6', DROUGHT: '#f59e0b', PEST: '#ef4444', STORM: '#8b5cf6', HAILSTORM: '#06b6d4', DISEASE: '#f97316', FIRE: '#dc2626'
    };
    return Object.entries(typeCounts)
      .map(([type, count]) => ({
        type,
        count,
        percentage: total > 0 ? Math.round((count / total) * 100) : 0,
        color: colorMap[type] || '#6b7280'
      }))
      .sort((a, b) => b.count - a.count);
  }
}
