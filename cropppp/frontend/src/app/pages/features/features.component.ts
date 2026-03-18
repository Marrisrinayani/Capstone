import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { PublicHeaderComponent } from '../../components/public-header/public-header.component';
import { PublicFooterComponent } from '../../components/public-footer/public-footer.component';

interface Feature {
  title: string;
  description: string;
  icon: string;
}

@Component({
  selector: 'app-features',
  standalone: true,
  imports: [CommonModule, RouterModule, PublicHeaderComponent, PublicFooterComponent],
  templateUrl: './features.component.html',
  styleUrls: ['./features.component.css']
})
export class FeaturesComponent {
  features: Feature[] = [
    {
      title: 'Farmer Onboarding',
      description: 'Register farmers with verified land and personal details through a secure and streamlined digital process.',
      icon: 'user-plus'
    },
    {
      title: 'Agent Policy Enrollment',
      description: 'Agents can easily sell and enroll farmers in various crop insurance policies tailored to their specific needs.',
      icon: 'file-text'
    },
    {
      title: 'Claim Filing System',
      description: 'Quick and easy submission of crop damage claims by agents on behalf of farmers with digital documentation.',
      icon: 'alert-circle'
    },
    {
      title: 'Installment Payment Management',
      description: 'Flexible premium payment options through installments, making insurance more accessible for all farmers.',
      icon: 'credit-card'
    },
    {
      title: 'Policy Management Dashboard',
      description: 'Comprehensive overview of all active insurance policies with detailed coverage and status information.',
      icon: 'layout'
    },
    {
      title: 'Claim Tracking',
      description: 'Real-time monitoring of claim progress, from submission to final settlement and payout.',
      icon: 'search'
    }
  ];
}
