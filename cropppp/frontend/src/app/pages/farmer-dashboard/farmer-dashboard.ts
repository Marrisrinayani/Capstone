import { Component, OnInit, signal, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { AgentService, SubscriptionResponse } from '../../services/agent.service';
import { ClaimService, ClaimResponse } from '../../services/claim.service';
import { InstallmentService, InstallmentResponse } from '../../services/installment.service';
import { AlertDialogService } from '../../services/alert-dialog.service';
import { NavbarComponent } from '../../components/navbar/navbar.component';
import { DashboardHeaderComponent } from '../../components/dashboard-header/dashboard-header.component';
import { AlertDialogComponent } from '../../components/alert-dialog/alert-dialog.component';
import { LoadingService } from '../../services/loading.service';

@Component({
  selector: 'app-farmer-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, NavbarComponent, DashboardHeaderComponent, AlertDialogComponent],
  templateUrl: './farmer-dashboard.html',
  styleUrl: './farmer-dashboard.css',
})
export class FarmerDashboard implements OnInit {
  activeTab = signal('subscriptions');

  targetUserId = signal<number | null>(null);
  isAgentView = signal(false);
  farmerNameFromState = signal<string | null>(null);

  farmerProfileName = signal<string | null>(null);

  searchQuery = signal('');
  subscriptions = signal<SubscriptionResponse[]>([]);
  claims = signal<ClaimResponse[]>([]);
  installmentsMap = signal<Record<number, InstallmentResponse[]>>({});

  filteredSubscriptions = computed(() => {
    const query = this.searchQuery().toLowerCase().trim();
    if (!query) return this.subscriptions();

    return this.subscriptions().filter(s =>
      s.policyName.toLowerCase().includes(query) ||
      s.policyCode?.toLowerCase().includes(query) ||
      s.cropType?.toLowerCase().includes(query) ||
      s.status.toLowerCase().includes(query)
    );
  });

  filteredClaims = computed(() => {
    const query = this.searchQuery().toLowerCase().trim();
    if (!query) return this.claims();

    return this.claims().filter(c =>
      c.policyName.toLowerCase().includes(query) ||
      c.damageType.toLowerCase().includes(query) ||
      c.status.toLowerCase().includes(query) ||
      `CLM-${c.claimId}`.toLowerCase().includes(query)
    );
  });

  public authService = inject(AuthService);
  private agentService = inject(AgentService);
  private claimService = inject(ClaimService);
  private installmentService = inject(InstallmentService);
  private alertDialog = inject(AlertDialogService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  public loadingService = inject(LoadingService);

  ngOnInit(): void {
    const navState = history.state;
    if (navState && navState.farmerName) {
      this.farmerNameFromState.set(navState.farmerName);
    }

    this.route.params.subscribe(params => {
      const idParam = params['id'];
      if (idParam) {
        this.targetUserId.set(Number(idParam));
        this.isAgentView.set(true);
      } else {
        this.targetUserId.set(this.authService.userId());
        this.isAgentView.set(false);
      }
      
      this.loadingService.show();
      setTimeout(() => {
        this.loadingService.hide();
      }, 1200);
      
      this.loadAllData();
    });
  }

  loadAllData(): void {
    const userId = this.targetUserId();
    if (userId) {
      this.loadingService.show();
      this.agentService.getFarmerSubscriptions(userId).subscribe({
        next: (subs) => {
          console.log('Loaded subscriptions:', subs);
          this.subscriptions.set(subs);
          subs.forEach(s => {
            console.log(`Subscription ${s.subscriptionId}: installments=${s.numberOfInstallments}, paid=${s.paidInstallments}, total=${s.totalPremium}`);
            this.loadInstallments(s.subscriptionId);
          });
        },
        error: (err) => {
          console.error('Error loading subscriptions:', err);
          if (err.status === 404) {
            // Farmer not found, redirect to agent dashboard
            this.alertDialog.warning('Farmer Not Found', 'Redirecting to agent dashboard.');
            this.router.navigate(['/agent/dashboard']);
            return;
          }
        }
      });

      this.claimService.getFarmerClaims(userId).subscribe({
        next: (claims) => {
          this.claims.set(claims);
          this.loadingService.hide();
        },
        error: (err) => {
          console.error('Error loading claims:', err);
          this.loadingService.hide();
        }
      });

      if (this.isAgentView()) {
        this.agentService.getAgentFarmers().subscribe({
          next: (farmers) => {
            const farmer = farmers.find(f => f.userId === userId);
            if (farmer) {
              this.farmerProfileName.set(farmer.fullName);
            } else {
              console.warn(`Farmer with ID ${userId} not found in agent's farmers list`);
            }
          },
          error: (err) => console.error('Error loading agent farmers:', err)
        });
      }
    }
  }

  loadInstallments(subId: number): void {
    console.log(`Loading installments for subscription ${subId}`);
    this.installmentService.getInstallmentsBySubscription(subId).subscribe({
      next: (data) => {
        console.log(`Loaded ${data.length} installments for subscription ${subId}:`, data);
        this.installmentsMap.update(map => ({ ...map, [subId]: data }));
      },
      error: (err) => {
        console.error(`Error loading installments for sub ${subId}:`, err);
        // If installments API fails, we can still show basic info from subscription
      }
    });
  }

  payInstallment(): void {
    const inst = this.gatewayInstallment();
    const sub = this.selectedSubscriptionForPayment();
    if (!inst || !sub) return;

    this.isProcessingPayment.set(true);

    // Simulate gateway delay
    setTimeout(() => {
      this.installmentService.payInstallment(inst.installmentId).subscribe({
        next: () => {
          this.isProcessingPayment.set(false);
          this.gatewayInstallment.set(null);
          // Refresh installment data
          this.loadInstallments(sub.subscriptionId);
          // Also refresh subscription data to update progress
          this.loadAllData();
        },
        error: (err) => {
          this.isProcessingPayment.set(false);
          const msg = err.error?.message || 'Payment failed';
          this.alertDialog.error('Payment Failed', msg);
        }
      });
    }, 1200);
  }

  getInstallmentActionState(installment: InstallmentResponse, allInstallments: InstallmentResponse[]): { state: string, text: string } {
    if (installment.status === 'PAID') {
      return { state: 'paid', text: 'Paid ✓' };
    }

    const previousUnpaid = allInstallments.some(i => i.installmentNumber < installment.installmentNumber && i.status !== 'PAID');
    if (previousUnpaid) {
      return { state: 'locked', text: 'Locked' };
    }

    // Proactively handle OVERDUE from backend
    if (installment.status === 'OVERDUE') {
      return { state: 'due', text: 'Overdue (Pay)' };
    }

    const today = new Date().toISOString().split('T')[0];
    if (today >= installment.dueDate) {
      return { state: 'due', text: 'Due' };
    }

    return { state: 'upcoming', text: 'Upcoming' };
  }

  // ---- Payment Gateway Modal ----
  isPaymentModalOpen = signal(false);
  selectedSubscriptionForPayment = signal<SubscriptionResponse | null>(null);
  gatewayInstallment = signal<InstallmentResponse | null>(null);
  isProcessingPayment = signal(false);

  openPaymentModal(sub: SubscriptionResponse): void {
    this.selectedSubscriptionForPayment.set(sub);
    this.gatewayInstallment.set(null); // Show list first
    this.isPaymentModalOpen.set(true);
    
    // Ensure installments are loaded for this subscription
    if (!this.installmentsMap()[sub.subscriptionId] || this.installmentsMap()[sub.subscriptionId].length === 0) {
      console.log(`Loading installments for payment modal, subscription ${sub.subscriptionId}`);
      this.loadInstallments(sub.subscriptionId);
    }
  }

  checkoutInstallment(inst: InstallmentResponse): void {
    this.gatewayInstallment.set(inst);
  }

  cancelCheckout(): void {
    this.gatewayInstallment.set(null);
  }

  closePaymentModal(): void {
    this.isPaymentModalOpen.set(false);
    this.selectedSubscriptionForPayment.set(null);
    this.gatewayInstallment.set(null);
  }

  getInstallmentProgress(subId: number) {
    // First try to get data from subscription response
    const subscription = this.subscriptions().find(s => s.subscriptionId === subId);
    if (subscription && subscription.numberOfInstallments > 1) {
      const totalAmount = subscription.totalPremium || subscription.premiumPaid;
      const paidAmount = subscription.premiumPaid || 0;
      const paidCount = subscription.paidInstallments || 0;
      const totalCount = subscription.numberOfInstallments || 1;
      const percentage = totalCount > 0 ? (paidCount / totalCount) * 100 : 0;

      return {
        paidAmount,
        totalAmount,
        paidCount,
        totalCount,
        Math,
        percentage
      };
    }

    // Fallback to installments map for detailed data
    const installs = this.installmentsMap()[subId] || [];
    if (!installs.length) {
      // If no installments data, use subscription data as fallback
      if (subscription) {
        return {
          paidAmount: subscription.premiumPaid || 0,
          totalAmount: subscription.totalPremium || subscription.premiumPaid || 0,
          paidCount: subscription.allInstallmentsPaid ? subscription.numberOfInstallments : (subscription.paidInstallments || 1),
          totalCount: subscription.numberOfInstallments || 1,
          Math,
          percentage: subscription.allInstallmentsPaid ? 100 : ((subscription.paidInstallments || 1) / (subscription.numberOfInstallments || 1)) * 100
        };
      }
      return { paidAmount: 0, totalAmount: 0, paidCount: 0, totalCount: 0, Math: Math, percentage: 0 };
    }

    const paidInstalls = installs.filter(i => i.status === 'PAID');
    const totalAmount = installs.reduce((sum, i) => sum + i.amount, 0);
    const paidAmount = paidInstalls.reduce((sum, i) => sum + i.amount, 0);
    const percentage = installs.length > 0 ? (paidInstalls.length / installs.length) * 100 : 0;

    return {
      paidAmount,
      totalAmount,
      paidCount: paidInstalls.length,
      totalCount: installs.length,
      Math,
      percentage
    };
  }

  getNextPayment(subId: number) {
    // First try to get data from subscription response
    const subscription = this.subscriptions().find(s => s.subscriptionId === subId);
    if (subscription && subscription.nextInstallmentAmount && subscription.nextInstallmentDueDate) {
      return { 
        amount: subscription.nextInstallmentAmount, 
        date: subscription.nextInstallmentDueDate 
      };
    }

    // Fallback to installments map
    const installs = this.installmentsMap()[subId] || [];
    const pending = installs.find(i => i.status !== 'PAID');
    if (pending) {
      return { amount: pending.amount, date: pending.dueDate };
    }
    return null;
  }

  // Debug method to check installment data
  getInstallmentDebugInfo(subId: number) {
    const installments = this.installmentsMap()[subId] || [];
    console.log(`Debug: Subscription ${subId} has ${installments.length} installments:`, installments);
    return installments;
  }

  applyNewPolicy(): void {
    const userId = this.targetUserId();
    if (this.authService.hasRole('AGENT')) {
      this.router.navigate(['/agent/policy/new', userId]);
    } else {
      // For farmers, maybe they just see the list or contact agent
      // As per requirement "farmer can apply...", I'll let them navigate to the policy form (which is shared)
      this.router.navigate(['/agent/policy/new', userId]);
    }
  }

  applyClaim(subId: number): void {
    const subscription = this.subscriptions().find(s => s.subscriptionId === subId);
    if (!subscription) {
      this.alertDialog.error('Error', 'Subscription not found');
      return;
    }
    
    if (!this.canFileClaim(subscription)) {
      const premiumPaid = subscription.premiumPaid || 0;
      if (premiumPaid <= 0) {
        this.alertDialog.warning('Payment Required', 'You must pay at least one premium installment before filing a claim. Please make a payment first.');
      } else {
        this.alertDialog.info('Policy Not Eligible', 'This policy is not eligible for claims at this time.');
      }
      return;
    }
    
    this.router.navigate(['/agent/claim/new', subId]);
  }

  canFileClaim(subscription: SubscriptionResponse): boolean {
    // Policy must be ACTIVE
    if (subscription.status !== 'ACTIVE') {
      return false;
    }
    
    // Must have paid at least some premium
    const premiumPaid = subscription.premiumPaid || 0;
    return premiumPaid > 0;
  }

  goBackToAgent(): void {
    this.router.navigate(['/agent/dashboard']);
  }

  // ---- Metrics ----

  activePolicesCount = computed(() => this.subscriptions().filter(s => s.status === 'ACTIVE').length);
  pendingClaimsCount = computed(() => this.claims().filter(c => c.status === 'PENDING' || c.status === 'UNDER_REVIEW').length);
  totalCoverage = computed(() => this.subscriptions()
    .filter(s => s.status === 'ACTIVE')
    .reduce((sum, s) => sum + (s.coverageAmount || 0), 0)
  );

  dashboardTitle = computed(() => {
    if (this.isAgentView()) {
      const stateName = this.farmerNameFromState();
      if (stateName) return `Hii ${stateName}`;

      const profileName = this.farmerProfileName();
      if (profileName) return `Hii ${profileName}`;

      const subs = this.subscriptions();
      if (subs.length > 0 && subs[0].farmerName) return `Hii ${subs[0].farmerName}`;

      const claimsList = this.claims();
      if (claimsList.length > 0 && claimsList[0].farmerName) return `Hii ${claimsList[0].farmerName}`;

      return 'Hii Farmer';
    } else {
      const myName = this.authService.userName();
      const firstName = myName ? myName.split(' ')[0] : '';
      return firstName ? `Hii ${firstName}` : 'Hii';
    }
  });

  dashboardSubtitle = computed(() => {
    return this.isAgentView()
      ? 'Review farmer history and active policies.'
      : 'Manage your agricultural insurance and track claims.';
  });

  formatDate(dateStr: string): string {
    if (!dateStr) return 'N/A';
    return new Date(dateStr).toLocaleDateString();
  }

  getStatusIcon(status: string): string {
    return '';
  }
}
