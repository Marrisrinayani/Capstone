import { Component, OnInit, signal, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { AdminService, AgentResponse, UserResponse, SubscriptionResponse } from '../../services/admin.service';
import { PolicyService, PolicyRequest, PolicyResponse, PageResponse } from '../../services/policy.service';
import { ClaimService, ClaimResponse } from '../../services/claim.service';
import { LoadingService } from '../../services/loading.service';
import { AlertDialogService } from '../../services/alert-dialog.service';
import { NavbarComponent } from '../../components/navbar/navbar.component';
import { DashboardHeaderComponent } from '../../components/dashboard-header/dashboard-header.component';
import { AlertDialogComponent } from '../../components/alert-dialog/alert-dialog.component';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    NavbarComponent,
    DashboardHeaderComponent,
    AlertDialogComponent
  ],
  templateUrl: './admin-dashboard.html',
  styleUrl: './admin-dashboard.css',
})
export class AdminDashboard implements OnInit {
  activeTab = signal('overview');
  errorMessage = signal('');
  successMessage = signal('');
  showPolicyForm = signal(false);
  editingPolicy = signal<PolicyResponse | null>(null);
  searchQuery = signal('');
  statusFilter = signal('ALL');

  // Data signals
  pendingAgentsData = signal<AgentResponse[]>([]);
  activeAgentsData = signal<AgentResponse[]>([]);
  claimOfficers = signal<UserResponse[]>([]);
  policies = signal<PolicyResponse[]>([]);
  policyPageData = signal<PageResponse<PolicyResponse> | null>(null);
  allClaims = signal<ClaimResponse[]>([]);
  subscriptions = signal<SubscriptionResponse[]>([]);

  // Pagination signals
  currentPolicyPage = signal(0);
  policyPageSize = signal(5);
  policyLoading = signal(false);

  // Make Math available in template
  Math = Math;

  // Computed aliases for template consistency
  pendingAgents = computed(() => this.pendingAgentsData());
  activeAgents = computed(() => this.activeAgentsData());

  // Pagination computed properties
  paginatedPolicies = computed(() => this.policyPageData()?.content || []);
  totalPolicyPages = computed(() => this.policyPageData()?.totalPages || 0);
  totalPolicyElements = computed(() => this.policyPageData()?.totalElements || 0);
  hasPreviousPage = computed(() => this.policyPageData()?.hasPrevious || false);
  hasNextPage = computed(() => this.policyPageData()?.hasNext || false);
  isFirstPage = computed(() => this.policyPageData()?.first || true);
  isLastPage = computed(() => this.policyPageData()?.last || true);

  // KPI Computed signals - only for data we can actually get
  activePolicies = computed(() => this.policies().filter(p => p.isActive).length);
  totalPolicies = computed(() => this.totalPolicyElements()); // Use paginated total
  pendingAgentsCount = computed(() => this.pendingAgents().length);
  totalClaimOfficers = computed(() => this.claimOfficers().length);
  pendingClaims = computed(() =>
    this.allClaims().filter(c => c.status === 'PENDING' || c.status === 'UNDER_REVIEW').length
  );
  approvedClaims = computed(() =>
    this.allClaims().filter(c => c.status === 'APPROVED' || c.status === 'PAID').length
  );
  totalClaimPayout = computed(() =>
    this.allClaims()
      .filter(c => c.status === 'APPROVED' || c.status === 'PAID')
      .reduce((sum, c) => sum + (c.approvedAmount || 0), 0)
  );
  totalPremiumCollected = computed(() => {
    const subscriptions = this.subscriptions();
    if (!subscriptions || subscriptions.length === 0) {
      return 0;
    }
    
    const total = subscriptions
      .filter(s => s.premiumPaid && s.premiumPaid > 0) // Only count subscriptions with actual payments
      .reduce((sum, s) => sum + s.premiumPaid, 0);
    
    return total;
  });
  totalSubscriptions = computed(() => this.subscriptions().length);
  activeSubscriptions = computed(() =>
    this.subscriptions().filter(s => s.status === 'ACTIVE').length
  );
  totalApprovedAgents = computed(() =>
    this.subscriptions()
      .map(s => s.agentId)
      .filter((agentId, index, arr) => arr.indexOf(agentId) === index)
      .length
  );

  getSystemAlerts(): { level: string; message: string; icon: string }[] {
    const alerts: { level: string; message: string; icon: string }[] = [];
    if (this.pendingClaims() > 0)
      alerts.push({ level: 'warning', message: `${this.pendingClaims()} claim(s) pending officer review`, icon: '' });
    if (this.pendingAgents().length > 0)
      alerts.push({ level: 'warning', message: `${this.pendingAgents().length} agent application(s) awaiting approval`, icon: '' });
    const activePoliciesCount = this.activePolicies();
    if (activePoliciesCount === 0)
      alerts.push({ level: 'info', message: 'No active policies — create a policy to get started', icon: '' });
    const activeSubsCount = this.activeSubscriptions();
    const approvedAgentsCount = this.totalApprovedAgents();
    if (activeSubsCount === 0 && activePoliciesCount > 0 && approvedAgentsCount > 0)
      alerts.push({ level: 'info', message: 'No active subscriptions — agents can start selling policies', icon: '' });
    if (approvedAgentsCount === 0 && this.pendingAgents().length === 0)
      alerts.push({ level: 'info', message: 'No approved agents — approve agent applications to start sales', icon: '' });
    if (alerts.length === 0)
      alerts.push({ level: 'success', message: 'All systems running normally', icon: '' });
    return alerts;
  }

  getRecentActivity(): { type: string; text: string; time: string }[] {
    const activities: { type: string; text: string; time: string }[] = [];
    // Build from real loaded data
    const recentClaims = [...this.allClaims()]
      .sort((a, b) => new Date(b.filedDate).getTime() - new Date(a.filedDate).getTime())
      .slice(0, 2);
    recentClaims.forEach(c => activities.push({
      type: c.status === 'APPROVED' ? 'success' : c.status === 'REJECTED' ? 'error' : 'claim',
      text: `Claim ${c.claimNumber} ${c.status.toLowerCase().replace('_', ' ')} — ${c.farmerName}`,
      time: this.formatDate(c.filedDate)
    }));

    const recentSubscriptions = [...this.subscriptions()]
      .sort((a, b) => new Date(b.subscriptionDate).getTime() - new Date(a.subscriptionDate).getTime())
      .slice(0, 2);
    recentSubscriptions.forEach(s => activities.push({
      type: 'policy',
      text: `Policy ${s.policyCode} sold to ${s.farmerName} by ${s.agentName}`,
      time: this.formatDate(s.subscriptionDate)
    }));

    const recentAgents = [...this.pendingAgents()].slice(0, 1);
    recentAgents.forEach(a => activities.push({
      type: 'agent',
      text: `Agent ${a.fullName} applied (${a.territory})`,
      time: this.formatDate(a.createdAt)
    }));

    return activities.slice(0, 5);
  }

  getSystemHealth(): { label: string; status: string; ok: boolean }[] {
    return [
      { label: 'API Status', status: 'Online', ok: true },
      { label: 'Claims Engine', status: 'Running', ok: true },
      { label: 'AI Risk Engine', status: 'Active', ok: true },
      { label: 'Database', status: 'Healthy', ok: true },
    ];
  }

  // Filtered data
  filteredPendingAgents = computed(() => {
    const query = this.searchQuery().toLowerCase();
    return this.pendingAgents().filter(agent =>
      agent.fullName.toLowerCase().includes(query) ||
      agent.email.toLowerCase().includes(query) ||
      agent.territory.toLowerCase().includes(query)
    );
  });

  filteredActiveAgents = computed(() => {
    const query = this.searchQuery().toLowerCase();
    return this.activeAgents().filter(agent =>
      agent.fullName.toLowerCase().includes(query) ||
      agent.email.toLowerCase().includes(query) ||
      agent.territory.toLowerCase().includes(query)
    );
  });

  filteredClaimOfficers = computed(() => {
    const query = this.searchQuery().toLowerCase();
    return this.claimOfficers().filter(officer =>
      officer.fullName.toLowerCase().includes(query) ||
      officer.email.toLowerCase().includes(query) ||
      (officer.phone && officer.phone.includes(query))
    );
  });

  filteredPolicies = computed(() => {
    const query = this.searchQuery().toLowerCase();
    const filter = this.statusFilter();
    let filtered = this.paginatedPolicies(); // Use paginated policies

    if (filter === 'ACTIVE') filtered = filtered.filter(p => p.isActive);
    if (filter === 'INACTIVE') filtered = filtered.filter(p => !p.isActive);

    if (query) {
      filtered = filtered.filter(p =>
        p.policyName.toLowerCase().includes(query) ||
        p.policyCode.toLowerCase().includes(query) ||
        p.cropType.toLowerCase().includes(query)
      );
    }

    return filtered;
  });

  filteredClaims = computed(() => {
    const query = this.searchQuery().toLowerCase();
    const filter = this.statusFilter();
    let filtered = this.allClaims();

    if (filter !== 'ALL') filtered = filtered.filter(c => c.status === filter);

    if (query) {
      filtered = filtered.filter(c =>
        c.claimNumber.toLowerCase().includes(query) ||
        c.farmerName.toLowerCase().includes(query) ||
        c.policyName.toLowerCase().includes(query)
      );
    }

    return filtered;
  });

  // Chart data
  claimsByStatus = computed(() => {
    const claims = this.allClaims();
    if (!claims || claims.length === 0) {
      return {
        pending: 0,
        underReview: 0,
        approved: 0,
        rejected: 0,
        paid: 0
      };
    }

    return {
      pending: claims.filter(c => c.status === 'PENDING').length,
      underReview: claims.filter(c => c.status === 'UNDER_REVIEW').length,
      approved: claims.filter(c => c.status === 'APPROVED').length,
      rejected: claims.filter(c => c.status === 'REJECTED').length,
      paid: claims.filter(c => c.status === 'PAID').length
    };
  });

  public authService = inject(AuthService);
  private adminService = inject(AdminService);
  private policyService = inject(PolicyService);
  private claimService = inject(ClaimService);
  public loadingService = inject(LoadingService);
  private alertDialog = inject(AlertDialogService);

  ngOnInit(): void {
    // Show global premium loading for 1.2 seconds on page load
    this.loadingService.show();
    setTimeout(() => {
      this.loadingService.hide();
    }, 1200);
    
    this.loadAllData();
  }

  loadAllData(): void {
    this.loadPendingAgents();
    this.loadActiveAgents();
    this.loadClaimOfficers();
    this.loadPolicies(); // Keep this for statistics
    this.loadPoliciesPaginated(); // Use paginated method for table
    this.loadAllClaims();
    this.loadSubscriptions();
  }

  loadAllClaims(): void {
    console.log('Loading claims for user:', this.authService.currentUser());
    console.log('User role:', this.authService.userRole());
    console.log('Token exists:', !!this.authService.getToken());

    this.claimService.getAllClaims().subscribe({
      next: (claims) => {
        console.log('Claims loaded successfully:', claims.length);
        console.log('Sample claim data:', claims[0]);
        console.log('All claim statuses:', claims.map(c => c.status));
        this.allClaims.set(claims);

        // Debug the computed properties
        setTimeout(() => {
          console.log('Claims by status:', this.claimsByStatus());
          console.log('Filtered claims:', this.filteredClaims().length);
        }, 100);
      },
      error: (err) => {
        console.error('Error loading claims:', err);
        if (err.status === 403) {
          console.error('Access denied - user may not be authenticated as admin');
          this.alertDialog.error('Access Denied', 'Please ensure you are logged in as an administrator.');
        } else if (err.status === 401) {
          console.error('Unauthorized - token may be expired');
          this.alertDialog.warning('Session Expired', 'Please log in again.');
          this.authService.logout();
        }
      }
    });
  }

  loadPendingAgents(): void {
    this.adminService.getPendingAgents().subscribe({
      next: (agents) => this.pendingAgentsData.set(agents),
      error: (err) => console.error('Error loading pending agents:', err)
    });
  }

  loadActiveAgents(): void {
    this.adminService.getAllApprovedAgents().subscribe({
      next: (agents) => this.activeAgentsData.set(agents),
      error: (err) => console.error('Error loading active agents:', err)
    });
  }

  loadClaimOfficers(): void {
    this.adminService.getAllClaimOfficers().subscribe({
      next: (officers) => this.claimOfficers.set(officers),
      error: (err) => console.error('Error loading officers:', err)
    });
  }

  loadPolicies(): void {
    this.policyService.getAllPolicies().subscribe({
      next: (policies) => this.policies.set(policies),
      error: (err) => console.error('Error loading policies:', err)
    });
  }

  loadPoliciesPaginated(page?: number, forceReload = false): void {
    const pageToLoad = page !== undefined ? page : this.currentPolicyPage();
    
    // Prevent loading the same page twice unless forced
    if (!forceReload && pageToLoad === this.currentPolicyPage() && this.policyPageData() !== null) {
      return;
    }
    
    this.policyLoading.set(true);
    this.policyService.getPoliciesPaginated(pageToLoad, this.policyPageSize()).subscribe({
      next: (pageData) => {
        this.policyPageData.set(pageData);
        this.currentPolicyPage.set(pageToLoad);
        this.policyLoading.set(false);
      },
      error: (err) => {
        console.error('Error loading paginated policies:', err);
        this.policyLoading.set(false);
      }
    });
  }

  // Pagination methods
  goToPolicyPage(page: number): void {
    if (page >= 0 && page < this.totalPolicyPages() && page !== this.currentPolicyPage()) {
      this.loadPoliciesPaginated(page);
    }
  }

  nextPolicyPage(): void {
    const nextPage = this.currentPolicyPage() + 1;
    if (nextPage < this.totalPolicyPages()) {
      this.loadPoliciesPaginated(nextPage);
    }
  }

  previousPolicyPage(): void {
    const prevPage = this.currentPolicyPage() - 1;
    if (prevPage >= 0) {
      this.loadPoliciesPaginated(prevPage);
    }
  }

  getPolicyPageNumbers(): number[] {
    const totalPages = this.totalPolicyPages();
    const currentPage = this.currentPolicyPage();
    const pages: number[] = [];
    
    // Show up to 5 page numbers around current page
    const start = Math.max(0, currentPage - 2);
    const end = Math.min(totalPages - 1, currentPage + 2);
    
    for (let i = start; i <= end; i++) {
      pages.push(i);
    }
    
    return pages;
  }

  // Keyboard navigation for pagination
  onPaginationKeydown(event: KeyboardEvent): void {
    if (this.policyLoading()) return;
    
    switch (event.key) {
      case 'ArrowLeft':
        event.preventDefault();
        this.previousPolicyPage();
        break;
      case 'ArrowRight':
        event.preventDefault();
        this.nextPolicyPage();
        break;
      case 'Home':
        event.preventDefault();
        this.goToPolicyPage(0);
        break;
      case 'End':
        event.preventDefault();
        this.goToPolicyPage(this.totalPolicyPages() - 1);
        break;
    }
  }

  loadSubscriptions(): void {
    this.adminService.getAllSubscriptions().subscribe({
      next: (subscriptions) => {
        console.log('Subscriptions loaded:', subscriptions.length);
        if (subscriptions.length > 0) {
          console.log('Sample subscription:', subscriptions[0]);
          console.log('Premium paid values:', subscriptions.map(s => ({ id: s.subscriptionId, paid: s.premiumPaid, status: s.paymentStatus })));
        }
        this.subscriptions.set(subscriptions);
      },
      error: (err) => {
        console.error('Error loading subscriptions:', err);
        if (err.status === 403 || err.status === 401) {
          console.error('Authentication error loading subscriptions');
        }
      }
    });
  }

  async approveAgent(agentId: number): Promise<void> {
    const confirmed = await this.alertDialog.warning(
      'Confirm Agent Approval', 
      'Are you sure you want to approve this agent application? This will activate their account and allow them to start working.'
    );
    
    if (!confirmed) {
      return; // User cancelled
    }

    this.adminService.approveAgent(agentId).subscribe({
      next: () => {
        this.loadPendingAgents();
        this.alertDialog.success('Success', 'Agent approved successfully!');
      },
      error: (err) => this.alertDialog.error('Error', 'Error approving agent: ' + err.error?.message)
    });
  }

  async rejectAgent(agentId: number): Promise<void> {
    const confirmed = await this.alertDialog.warning(
      'Confirm Agent Rejection', 
      'Are you sure you want to reject this agent application? This action cannot be undone.'
    );
    
    if (!confirmed) {
      return; // User cancelled
    }

    this.adminService.rejectAgent(agentId).subscribe({
      next: () => {
        this.loadPendingAgents();
        this.alertDialog.success('Success', 'Agent rejected successfully!');
      },
      error: (err) => this.alertDialog.error('Error', 'Error rejecting agent: ' + err.error?.message)
    });
  }

  async removeAgent(agentId: number): Promise<void> {
    const confirmed = await this.alertDialog.warning(
      'Confirm Agent Removal', 
      'Are you sure you want to completely remove this agent? This action will deactivate their account and cannot be undone.'
    );
    
    if (!confirmed) {
      return; // User cancelled
    }

    this.adminService.removeAgent(agentId).subscribe({
      next: () => {
        this.loadActiveAgents();
        this.alertDialog.success('Success', 'Agent removed successfully!');
      },
      error: (err) => this.alertDialog.error('Error', 'Error removing agent: ' + err.error?.message)
    });
  }

  async removeClaimOfficer(officerId: number): Promise<void> {
    const confirmed = await this.alertDialog.warning(
      'Confirm Officer Removal', 
      'Are you sure you want to remove this claim officer? This will deactivate their account and cannot be undone.'
    );
    
    if (!confirmed) {
      return; // User cancelled
    }

    this.adminService.removeClaimOfficer(officerId).subscribe({
      next: () => {
        this.loadClaimOfficers();
        this.alertDialog.success('Success', 'Claim officer removed successfully!');
      },
      error: (err) => this.alertDialog.error('Error', 'Error removing claim officer: ' + err.error?.message)
    });
  }


  async deactivatePolicy(policyId: number): Promise<void> {
    const confirmed = await this.alertDialog.warning(
      'Confirm Deactivation', 
      'Are you sure you want to deactivate this policy? This action will make the policy unavailable for new subscriptions.'
    );
    
    if (!confirmed) {
      return; // User cancelled
    }

    this.policyService.deactivatePolicy(policyId).subscribe({
      next: () => {
        // Optimistically update the local data immediately
        this.updatePolicyStatusLocally(policyId, false);
        this.alertDialog.success('Success', 'Policy deactivated successfully!');
        
        // Also reload data in background to ensure consistency
        setTimeout(() => {
          this.loadPoliciesPaginated(undefined, true);
        }, 100);
      },
      error: (err) => {
        this.alertDialog.error('Error', err.error?.message || 'Failed to deactivate policy');
        // Reload data on error to ensure consistency
        this.loadPoliciesPaginated(undefined, true);
      }
    });
  }

  activatePolicy(policyId: number): void {
    this.policyService.activatePolicy(policyId).subscribe({
      next: () => {
        // Optimistically update the local data immediately
        this.updatePolicyStatusLocally(policyId, true);
        this.alertDialog.success('Success', 'Policy activated successfully!');
        
        // Also reload data in background to ensure consistency
        setTimeout(() => {
          this.loadPoliciesPaginated(undefined, true);
        }, 100);
      },
      error: (err) => {
        this.alertDialog.error('Error', err.error?.message || 'Failed to activate policy');
        // Reload data on error to ensure consistency
        this.loadPoliciesPaginated(undefined, true);
      }
    });
  }

  // Derived from loaded policies (admin-compatible, no extra endpoint needed)
  getPoliciesByCrop(): { key: string, value: number }[] {
    // Use all policies for statistics, not just current page
    const allPolicies = this.policies();
    const cropCounts: { [k: string]: number } = {};
    allPolicies.forEach(p => {
      cropCounts[p.cropType] = (cropCounts[p.cropType] || 0) + 1;
    });
    return Object.entries(cropCounts)
      .map(([key, value]) => ({ key, value }))
      .sort((a, b) => b.value - a.value);
  }

  formatDate(dateStr: string): string {
    return new Date(dateStr).toLocaleDateString();
  }

  formatCurrency(amount: number): string {
    return '₹' + (amount / 100000).toFixed(2) + 'L';
  }

  getStatusColor(status: string): string {
    const colors: { [key: string]: string } = {
      'PENDING': 'orange',
      'UNDER_REVIEW': 'blue',
      'APPROVED': 'green',
      'REJECTED': 'red',
      'PAID': 'purple',
      'ACTIVE': 'green',
      'INACTIVE': 'gray'
    };
    return colors[status] || 'gray';
  }

  clearFilters(): void {
    this.searchQuery.set('');
    this.statusFilter.set('ALL');
  }

  assignClaimToOfficer(claimId: number, officerId: string): void {
    if (!officerId) return;

    this.loadingService.show();
    this.adminService.assignClaim(claimId, Number(officerId)).subscribe({
      next: () => {
        this.successMessage.set('Claim assigned successfully!');
        this.loadAllClaims();
        this.loadingService.hide();
        setTimeout(() => this.successMessage.set(''), 3000);
      },
      error: (err) => {
        this.errorMessage.set(err.error?.message || 'Assignment failed');
        this.loadingService.hide();
        setTimeout(() => this.errorMessage.set(''), 3000);
      }
    });
  }

  // Helper method to update policy status locally for immediate UI feedback
  private updatePolicyStatusLocally(policyId: number, isActive: boolean): void {
    const currentData = this.policyPageData();
    if (currentData && currentData.content) {
      const updatedContent = currentData.content.map(policy => 
        policy.policyId === policyId 
          ? { ...policy, isActive: isActive }
          : policy
      );
      
      this.policyPageData.set({
        ...currentData,
        content: updatedContent
      });
    }
  }
}
