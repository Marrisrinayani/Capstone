import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { PublicHeaderComponent } from '../../components/public-header/public-header.component';
import { PublicFooterComponent } from '../../components/public-footer/public-footer.component';

interface PolicyCategory {
  title: string;
  description: string;
  coverage: string[];
  icon: string;
}

@Component({
  selector: 'app-policies',
  standalone: true,
  imports: [CommonModule, RouterModule, PublicHeaderComponent, PublicFooterComponent],
  templateUrl: './policies.component.html',
  styleUrls: ['./policies.component.css']
})
export class PoliciesComponent {
  policyCategories: PolicyCategory[] = [
    {
      title: 'Vegetable Crop Protection',
      description: 'Comprehensive coverage designed for vegetable farmers against pests, floods, and seasonal damage.',
      coverage: [
        'Protection against pests and diseases',
        'Flood and heavy rainfall damage',
        'Post-harvest loss coverage',
        'Market price fluctuation support'
      ],
      icon: 'leaf'
    },
    {
      title: 'Fruit Orchard Protection',
      description: 'Insurance plans designed for orchard crops like mango, apple, and citrus to protect your long-term investment.',
      coverage: [
        'Unseasonal weather protection',
        'Hailstorm and high wind damage',
        'Tree mortality coverage',
        'Pest infestation management'
      ],
      icon: 'apple'
    },
    {
      title: 'Seasonal Crop Insurance',
      description: 'Protection for seasonal crops like wheat, rice, and pulses against variable weather and unpredictable pest damage.',
      coverage: [
        'Drought and water scarcity protection',
        'Localized calamity coverage',
        'Sowing/Planting failure protection',
        'Comprehensive pest protection'
      ],
      icon: 'cloud-sun'
    }
  ];
}
