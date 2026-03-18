import { Component, OnInit, signal, computed, effect, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { AuthService } from '../../services/auth.service';
import { AgentService, FarmerResponse, SubscriptionResponse } from '../../services/agent.service';
import { PolicyService, PolicyResponse } from '../../services/policy.service';
import { ClaimService, ClaimResponse } from '../../services/claim.service';
import { AlertDialogService } from '../../services/alert-dialog.service';
import { LoadingService } from '../../services/loading.service';
import { NavbarComponent } from '../../components/navbar/navbar.component';
import { DashboardHeaderComponent } from '../../components/dashboard-header/dashboard-header.component';
import { AlertDialogComponent } from '../../components/alert-dialog/alert-dialog.component';


@Component({
  selector: 'app-agent-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, NavbarComponent, DashboardHeaderComponent, AlertDialogComponent],
  templateUrl: './agent-dashboard.html',
  styleUrl: './agent-dashboard.css',
})
export class AgentDashboard implements OnInit {
  activeTab = signal('farmers');
  // Notification read state - persisted in localStorage
  alertsViewed = signal(false);
  private notificationReadKey = 'agent_notifications_read_timestamp';

  farmers = signal<FarmerResponse[]>([]);
  subscriptions = signal<SubscriptionResponse[]>([]);
  claims = signal<ClaimResponse[]>([]);
  policies = signal<PolicyResponse[]>([]);

  // Tables / Search State
  searchQuery = signal('');
  debouncedSearchQuery = signal('');
  statusFilter = signal('ALL');

  // Side Panel State
  sidePanelState = signal<{ isOpen: boolean, type: string, data: any }>({ isOpen: false, type: '', data: null });

  public authService = inject(AuthService);
  private agentService = inject(AgentService);
  private policyService = inject(PolicyService);
  private claimService = inject(ClaimService);
  private alertDialog = inject(AlertDialogService);
  private router = inject(Router);
  private loadingService = inject(LoadingService);

  constructor() {
    // Debounce search input
    let scrollTimer: any;
    effect(() => {
      const value = this.searchQuery();
      setTimeout(() => this.debouncedSearchQuery.set(value), 300);

      clearTimeout(scrollTimer);
      if (value.trim().length > 0) {
        scrollTimer = setTimeout(() => {
          const el = document.getElementById('data-tabs-section');
          if (el) el.scrollIntoView({ behavior: 'smooth', block: 'start' });
        }, 800);
      }
    }, { allowSignalWrites: true });

    // Removed automatic alert viewing - now handled by manual click
  }

  ngOnInit(): void {
    // Load the last read timestamp from localStorage
    this.loadNotificationReadState();
    
    // Show global loading for 1.2 seconds on page load
    this.loadingService.show();
    setTimeout(() => {
      this.loadingService.hide();
    }, 1200);
    
    // Data loading is handled by loadAllData
    this.loadAllData();

    // Set up periodic data refresh every 30 seconds for recent updates
    setInterval(() => {
      this.refreshRecentData();
    }, 30000);
  }

  loadAllData(): void {
    // Don't set loading here since it's handled in ngOnInit for page loads
    // Use forkJoin to wait for all initial data loads
    forkJoin({
      farmers: this.agentService.getAgentFarmersQuick().pipe(
        catchError(err => {
          console.error('Error loading farmers:', err);
          return of([]);
        })
      ),
      subscriptions: this.agentService.getAgentSubscriptionsQuick().pipe(
        catchError(err => {
          console.error('Error loading subscriptions:', err);
          return of([]);
        })
      ),
      claims: this.claimService.getAgentClaimsQuick().pipe(
        catchError(err => {
          console.error('Error loading claims:', err);
          return of([]);
        })
      ),
      policies: this.policyService.getActivePoliciesQuick().pipe(
        catchError(err => {
          console.error('Error loading policies:', err);
          return of([]);
        })
      )
    }).subscribe({
      next: (results) => {
        this.farmers.set(results.farmers);
        this.subscriptions.set(results.subscriptions);
        this.claims.set(results.claims);
        this.policies.set(results.policies);
        // Don't set loading to false here since it's handled by the timer in ngOnInit
      },
      error: (err) => {
        console.error('Error loading dashboard data:', err);
        // Don't set loading to false here since it's handled by the timer
        this.alertDialog.error(
          'Sync Error',
          'Some dashboard data could not be synchronized. Please check your connection and try logging in again.'
        );
      }
    });
  }

  loadFarmers(): void {
    this.agentService.getAgentFarmers().subscribe({
      next: (data) => this.farmers.set(data),
      error: (err) => {
        console.error('Error loading farmers:', err);
        this.alertDialog.error(
          'Loading Error',
          'Failed to load farmers data. Please try refreshing the page.'
        );
      }
    });
  }

  loadSubscriptions(): void {
    this.agentService.getAgentSubscriptions().subscribe({
      next: (data: any) => {
        const previousSubscriptions = this.subscriptions();
        this.subscriptions.set(data);
        
        // Only reset alerts viewed state if there are new expiring policies
        if (this.hasNewExpiringPolicies(previousSubscriptions, data)) {
          this.alertsViewed.set(false);
        }
      },
      error: (err: any) => {
        console.error('Error loading subscriptions:', err);
        this.alertDialog.error(
          'Loading Error',
          'Failed to load subscriptions data. Please try refreshing the page.'
        );
      }
    });
  }

  loadClaims(): void {
    this.claimService.getAgentClaims().subscribe({
      next: (data: any) => {
        const previousClaims = this.claims();
        this.claims.set(data);
        
        // Only reset alerts viewed state if there are new pending claims
        if (this.hasNewPendingClaims(previousClaims, data)) {
          this.alertsViewed.set(false);
        }
      },
      error: (err: any) => {
        console.error('Error loading claims:', err);
        this.alertDialog.error(
          'Loading Error',
          'Failed to load claims data. Please try refreshing the page.'
        );
      }
    });
  }

  loadPolicies(): void {
    this.policyService.getActivePolicies().subscribe({
      next: (data: any) => this.policies.set(data),
      error: (err: any) => {
        console.error('Error loading policies:', err);
        this.alertDialog.error(
          'Loading Error',
          'Failed to load policies data. Please try refreshing the page.'
        );
      }
    });
  }

  // Removed loadNotifications method - no longer using backend notifications

  scrollToData(): void {
    setTimeout(() => {
      const el = document.getElementById('data-tabs-section');
      if (el) el.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }, 100);
  }

  // ---- Alert Dialog Methods ----
  async showPendingClaimsAlert(): Promise<void> {
    const pendingCount = this.pendingClaimsCount();
    if (pendingCount > 0) {
      const result = await this.alertDialog.warning(
        'Pending Claims Alert',
        `You have ${pendingCount} pending claim${pendingCount > 1 ? 's' : ''} that need attention.\n\nWould you like to review them now?`,
        true
      );

      if (result) {
        this.activeTab.set('claims');
        this.statusFilter.set('PENDING');
        this.scrollToData();
      }
    }
  }

  // ---- Navigation Helpers ----

  onboardFarmer(): void {
    this.router.navigate(['/agent/farmer/new']);
  }

  sellPolicy(farmerId?: number): void {
    if (farmerId) {
      this.router.navigate(['/agent/policy/new', farmerId]);
    } else {
      this.router.navigate(['/agent/policy/new']);
    }
  }

  fileClaim(subId?: number): void {
    if (subId) {
      this.router.navigate(['/agent/claim/new', subId]);
    } else {
      this.router.navigate(['/agent/claim/new']);
    }
  }

  viewFarmerDashboard(farmer: FarmerResponse): void {
    this.router.navigate(['/farmer/dashboard', farmer.userId], { state: { farmerName: farmer.fullName } });
  }

  // ---- Computed Signals for Tables & Dashboard ----

  filteredFarmers = computed(() => {
    const query = this.debouncedSearchQuery().toLowerCase();
    let result = this.farmers();
    if (query) {
      result = result.filter(f =>
        f.fullName.toLowerCase().includes(query) ||
        f.phone.includes(query) ||
        f.email.toLowerCase().includes(query)
      );
    }
    return result;
  });

  filteredSubscriptions = computed(() => {
    const query = this.debouncedSearchQuery().toLowerCase();
    const status = this.statusFilter();
    let result = this.subscriptions();
    if (status !== 'ALL') result = result.filter(s => s.status === status);
    if (query) {
      result = result.filter(s =>
        s.farmerName.toLowerCase().includes(query) ||
        s.policyName.toLowerCase().includes(query)
      );
    }
    return result;
  });

  filteredClaims = computed(() => {
    const query = this.debouncedSearchQuery().toLowerCase();
    const status = this.statusFilter();
    let result = this.claims();
    if (status !== 'ALL') result = result.filter(c => c.status === status);
    if (query) {
      result = result.filter(c =>
        c.claimNumber.toLowerCase().includes(query) ||
        c.farmerName.toLowerCase().includes(query) ||
        c.policyName.toLowerCase().includes(query)
      );
    }
    return result;
  });

  expiringPolicies = computed(() => {
    return this.subscriptions()
      .filter(s => {
        if (!s.endDate) return false;
        const endDate = new Date(s.endDate);
        const today = new Date();
        const daysUntilExpiry = Math.floor((endDate.getTime() - today.getTime()) / (1000 * 60 * 60 * 24));
        return daysUntilExpiry > 0 && daysUntilExpiry <= 60 && s.status === 'ACTIVE';
      })
      .map(s => {
        const endDate = new Date(s.endDate);
        const startDate = new Date(s.startDate);
        const today = new Date();
        const daysUntilExpiry = Math.floor((endDate.getTime() - today.getTime()) / (1000 * 60 * 60 * 24));
        const totalDuration = Math.floor((endDate.getTime() - startDate.getTime()) / (1000 * 60 * 60 * 24));
        const daysPassed = Math.floor((today.getTime() - startDate.getTime()) / (1000 * 60 * 60 * 24));
        const progress = totalDuration > 0 ? Math.min(100, Math.max(0, (daysPassed / totalDuration) * 100)) : 100;
        return { ...s, daysUntilExpiry, progressPercentage: progress };
      })
      .sort((a, b) => a.daysUntilExpiry - b.daysUntilExpiry);
  });

  recommendedActions = computed(() => {
    const actions: Array<{ title: string, subtitle: string, icon: string, action: () => void }> = [];
    const expiring = this.expiringPolicies();
    if (expiring.length > 0) {
      actions.push({
        title: `Renew policy for ${expiring[0].farmerName}`,
        subtitle: `Policy expiring in ${expiring[0].daysUntilExpiry} days`,
        icon: 'refresh',
        action: () => this.sellPolicy(expiring[0].farmerId)
      });
    }

    const pendingClaims = this.claims().filter(c => c.status === 'PENDING' || c.status === 'UNDER_REVIEW');
    pendingClaims.forEach(claim => {
      actions.push({
        title: `Review ${claim.farmerName}'s claim`,
        subtitle: `Claim #${claim.claimNumber} status check`,
        icon: 'clipboard',
        action: () => {
          this.activeTab.set('claims');
          this.statusFilter.set('PENDING');
          this.openSidePanel('claim', claim);
        }
      });
    });

    const uninsuredFarmers = this.farmers().filter(f =>
      !this.subscriptions().some(s => s.farmerId === f.userId && s.status === 'ACTIVE')
    );
    if (uninsuredFarmers.length > 0) {
      actions.push({
        title: `Onboard ${uninsuredFarmers[0].fullName}`,
        subtitle: 'Farmer has no active policies',
        icon: 'user-plus',
        action: () => this.sellPolicy(uninsuredFarmers[0].userId)
      });
    }

    return actions.slice(0, 5);
  });

  dashboardInsights = computed(() => {
    const policyCounts: { [key: string]: number } = {};
    let mostSold = 'N/A';
    let maxCount = 0;
    this.subscriptions().forEach(s => {
      policyCounts[s.policyName] = (policyCounts[s.policyName] || 0) + 1;
      if (policyCounts[s.policyName] > maxCount) {
        maxCount = policyCounts[s.policyName];
        mostSold = s.policyName;
      }
    });

    const damageCounts: { [key: string]: number } = {};
    let mostCommonDamage = 'N/A';
    let maxDamageCount = 0;
    this.claims().forEach(c => {
      damageCounts[c.damageType] = (damageCounts[c.damageType] || 0) + 1;
      if (damageCounts[c.damageType] > maxDamageCount) {
        maxDamageCount = damageCounts[c.damageType];
        mostCommonDamage = c.damageType;
      }
    });

    return {
      mostSoldPolicy: mostSold,
      policySalesCount: maxCount,
      mostCommonDamage: mostCommonDamage,
      damageCount: maxDamageCount
    };
  });

  pipelineStats = computed(() => {
    const allClaims = this.claims();
    const pending = allClaims.filter(c => c.status === 'PENDING').length;
    const investigation = allClaims.filter(c => c.status === 'UNDER_REVIEW').length;
    const approved = allClaims.filter(c => c.status === 'APPROVED' || c.status === 'PAID').length;

    const total = pending + investigation + approved || 1; // avoid div by zero

    return [
      { label: 'Pending Review', count: pending, color: '#f59e0b', percentage: (pending / total) * 100 },
      { label: 'Under Investigation', count: investigation, color: '#3b82f6', percentage: (investigation / total) * 100 },
      { label: 'Approved & Paid', count: approved, color: '#10b981', percentage: (approved / total) * 100 }
    ];
  });

  // ---- UI Helpers ----

  openSidePanel(type: string, data: any): void {
    this.sidePanelState.set({ isOpen: true, type, data });
  }

  closeSidePanel(): void {
    this.sidePanelState.set({ isOpen: false, type: '', data: null });
  }

  clearFilters(): void {
    this.searchQuery.set('');
    this.debouncedSearchQuery.set('');
    this.statusFilter.set('ALL');
  }

  formatDate(dateStr: string | Date | undefined): string {
    if (!dateStr) return 'N/A';
    return new Date(dateStr).toLocaleDateString();
  }

  // Metrics
  totalFarmers = computed(() => this.farmers().length);
  claimsAssisted = computed(() => this.claims().length);
  pendingClaimsCount = computed(() => this.claims().filter(c => c.status === 'PENDING' || c.status === 'UNDER_REVIEW').length);
  premiumCollected = computed(() => this.subscriptions().reduce((sum, sub) => sum + (sub.premiumPaid || 0), 0));

  unreadNotificationsCount = computed(() => {
    const readTimestamp = this.getNotificationReadTimestamp();
    
    // Count pending claims created after the last read timestamp
    const pendingClaims = this.claims().filter(c => {
      const isRelevant = c.status === 'PENDING' || c.status === 'UNDER_REVIEW';
      if (!isRelevant) return false;
      
      // If no read timestamp, show all
      if (!readTimestamp) return true;
      
      // Check if claim was filed after the last read time
      const claimTime = new Date(c.filedDate).getTime();
      return claimTime > readTimestamp;
    }).length;
    
    // Count expiring policies (within 7 days) that weren't seen before
    const expiringPolicies = this.expiringPolicies().filter(p => {
      const isExpiringSoon = p.daysUntilExpiry <= 7;
      if (!isExpiringSoon) return false;
      
      // If no read timestamp, show all
      if (!readTimestamp) return true;
      
      // For expiring policies, we consider them "new" if they entered the 7-day window after last read
      // This is approximate - in a real system you'd track when policies enter the warning period
      const subscriptionTime = new Date(p.subscriptionDate).getTime();
      return subscriptionTime > readTimestamp;
    }).length;
    
    return pendingClaims + expiringPolicies;
  });

  // Method to clear notification count when bell is clicked
  clearNotificationCount(): void {
    const currentTime = new Date().getTime();
    localStorage.setItem(this.notificationReadKey, currentTime.toString());
    this.alertsViewed.set(true);
  }

  // Load notification read state from localStorage
  private loadNotificationReadState(): void {
    const readTimestamp = localStorage.getItem(this.notificationReadKey);
    if (readTimestamp) {
      // If notifications were read recently (within last hour), consider them still read
      const oneHourAgo = new Date().getTime() - (60 * 60 * 1000);
      if (parseInt(readTimestamp) > oneHourAgo) {
        this.alertsViewed.set(true);
      }
    }
  }

  // Get the timestamp when notifications were last read
  private getNotificationReadTimestamp(): number | null {
    const timestamp = localStorage.getItem(this.notificationReadKey);
    return timestamp ? parseInt(timestamp) : null;
  }

  // Recent activity
  recentActivity = (): Array<{ type: string, message: string, time: string, timeAgo: string }> => {
    const activities: any[] = [];

    // Add farmer registrations
    this.farmers().forEach(f => {
      if (f.onboardedDate) {
        activities.push({
          type: 'farmer',
          message: `${f.fullName} registered as farmer`,
          time: f.onboardedDate,
          originalDate: f.onboardedDate
        });
      }
    });

    // Add policy subscriptions
    this.subscriptions().forEach(s => {
      if (s.subscriptionDate) {
        activities.push({
          type: 'policy',
          message: `${s.farmerName} purchased ${s.policyName}`,
          time: s.subscriptionDate,
          originalDate: s.subscriptionDate
        });
      }
    });

    // Add claim activities
    this.claims().forEach(c => {
      if (c.filedDate) {
        activities.push({
          type: 'claim',
          message: `${c.farmerName} filed claim for ${c.damageType.toLowerCase()} damage`,
          time: c.filedDate,
          originalDate: c.filedDate
        });
      }

      // Add claim status updates if they have review dates
      if (c.reviewedDate && c.status !== 'PENDING') {
        const statusText = c.status === 'APPROVED' ? 'approved' :
          c.status === 'REJECTED' ? 'rejected' :
            c.status === 'PAID' ? 'paid' : 'updated';
        activities.push({
          type: 'claim-update',
          message: `${c.farmerName}'s claim ${statusText}`,
          time: c.reviewedDate,
          originalDate: c.reviewedDate
        });
      }
    });

    // Sort by original date (most recent first) and take top 5
    activities.sort((a, b) => {
      const dateA = new Date(a.originalDate).getTime();
      const dateB = new Date(b.originalDate).getTime();
      return dateB - dateA;
    });
    
    const result = activities.slice(0, 5).map(a => ({
      ...a,
      timeAgo: this.getTimeAgo(a.originalDate)
    }));
    
    return result;
  };

  getTimeAgo(date: Date | string): string {
    if (!date) return 'Unknown';
    
    const d = typeof date === 'string' ? new Date(date) : date;
    
    // Check if date is valid
    if (isNaN(d.getTime())) return 'Invalid date';
    
    const now = new Date();
    const seconds = Math.floor((now.getTime() - d.getTime()) / 1000);
    
    // Handle future dates
    if (seconds < 0) return 'Just now';
    
    if (seconds < 60) return 'Just now';
    
    const minutes = Math.floor(seconds / 60);
    if (minutes < 60) return `${minutes}m ago`;
    
    const hours = Math.floor(minutes / 60);
    if (hours < 24) return `${hours}h ago`;
    
    const days = Math.floor(hours / 24);
    if (days < 7) return `${days}d ago`;
    
    const weeks = Math.floor(days / 7);
    if (weeks < 4) return `${weeks}w ago`;
    
    // For older dates, show the actual date
    return d.toLocaleDateString();
  }

  getStatusIcon(status: string): string {
    return '';
  }

  async showDashboardInsights(): Promise<void> {
    const insights = this.dashboardInsights();
    const message = `Your Performance Summary:
 
Most Sold Policy: ${insights.mostSoldPolicy}
   (${insights.policySalesCount} sales)
 
Most Common Damage: ${insights.mostCommonDamage}
   (${insights.damageCount} claims)
 
Total Farmers: ${this.totalFarmers()}
Claims Assisted: ${this.claimsAssisted()}
Premium Collected: ₹${this.premiumCollected().toLocaleString()}`;

    await this.alertDialog.info('Dashboard Insights', message);
  }

  // Close notification dropdown when clicking outside
  closeNotificationDropdown(): void {
    // Dropdown removed, but keeping method for (click) outside handler if needed or removing if unused
  }


  // Check for notifications and show dialogs - updated to not use backend notifications
  async checkAndShowNotifications(): Promise<void> {
    // Check for pending claims via computed signal instead of notification service
    const pendingCount = this.pendingClaimsCount();
    if (pendingCount > 0) {
      await this.showPendingClaimsAlert();
    }

    // Check for expiring policies
    const expiring = this.expiringPolicies();
    if (expiring.length > 0) {
      // Show only if there are policies expiring in next 7 days
      const urgentExpiring = expiring.filter(p => p.daysUntilExpiry <= 7);
      if (urgentExpiring.length > 0) {
        await this.alertDialog.warning(
          'Urgent: Policies Expiring Soon!',
          `${urgentExpiring.length} polic${urgentExpiring.length > 1 ? 'ies expire' : 'y expires'} within 7 days!\n\nPlease contact farmers for renewal.`
        );
      }
    }
  }

  getDocumentCount(claimId: number): number {
    return Math.floor(Math.random() * 3) + 1;
  }

  // Refresh data for recent updates without showing loading spinner
  private refreshRecentData(): void {
    // Silently refresh claims and subscriptions for recent activity updates
    this.claimService.getAgentClaimsQuick().subscribe({
      next: (data: any) => {
        const previousClaims = this.claims();
        this.claims.set(data);
        if (this.hasNewPendingClaims(previousClaims, data)) {
          this.alertsViewed.set(false);
        }
      },
      error: (err) => console.error('Error refreshing claims:', err)
    });
    
    this.agentService.getAgentSubscriptionsQuick().subscribe({
      next: (data: any) => {
        const previousSubscriptions = this.subscriptions();
        this.subscriptions.set(data);
        if (this.hasNewExpiringPolicies(previousSubscriptions, data)) {
          this.alertsViewed.set(false);
        }
      },
      error: (err) => console.error('Error refreshing subscriptions:', err)
    });
  }


  // Helper method to check if there are new pending claims
  private hasNewPendingClaims(previousClaims: any[], newClaims: any[]): boolean {
    const previousPendingIds = previousClaims
      .filter(c => c.status === 'PENDING' || c.status === 'UNDER_REVIEW')
      .map(c => c.claimId);
    
    const newPendingIds = newClaims
      .filter(c => c.status === 'PENDING' || c.status === 'UNDER_REVIEW')
      .map(c => c.claimId);
    
    // Check if there are any new pending claim IDs
    return newPendingIds.some(id => !previousPendingIds.includes(id));
  }

  // Helper method to check if there are new expiring policies
  private hasNewExpiringPolicies(previousSubs: any[], newSubs: any[]): boolean {
    const getExpiringIds = (subs: any[]) => {
      return subs.filter(s => {
        if (!s.endDate) return false;
        const endDate = new Date(s.endDate);
        const today = new Date();
        const daysUntilExpiry = Math.floor((endDate.getTime() - today.getTime()) / (1000 * 60 * 60 * 24));
        return daysUntilExpiry > 0 && daysUntilExpiry <= 7 && s.status === 'ACTIVE';
      }).map(s => s.subscriptionId);
    };

    const previousExpiringIds = getExpiringIds(previousSubs);
    const newExpiringIds = getExpiringIds(newSubs);
    
    // Check if there are any new expiring policy IDs
    return newExpiringIds.some(id => !previousExpiringIds.includes(id));
  }

  // Method to call when notifications should be reset (e.g., when claims are resolved)
  resetNotificationState(): void {
    localStorage.removeItem(this.notificationReadKey);
    this.alertsViewed.set(false);
  }
}
