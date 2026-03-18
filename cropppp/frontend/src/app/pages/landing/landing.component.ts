import { Component, OnInit, OnDestroy, signal, effect, inject } from '@angular/core';
import { Router, RouterModule } from '@angular/router';
import { PublicHeaderComponent } from '../../components/public-header/public-header.component';
import { PublicFooterComponent } from '../../components/public-footer/public-footer.component';
import { CommonModule } from '@angular/common';

interface CarouselSlide {
  image: string;
  title: string;
  description: string;
}

interface Stat {
  value: number;
  label: string;
  suffix: string;
  current: number;
}

@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [CommonModule, RouterModule, PublicHeaderComponent, PublicFooterComponent],
  templateUrl: './landing.component.html',
  styleUrls: ['./landing.component.css']
})
export class LandingComponent implements OnInit, OnDestroy {
  currentSlide = signal(0);
  private intervalId: any;
  private animationFrameId: any;

  // Animated statistics
  stats = signal<Stat[]>([
    { value: 10000, label: 'Farmers Protected', suffix: '+', current: 0 },
    { value: 50, label: 'Claims Processed', suffix: 'Cr+', current: 0 },
    { value: 500, label: 'Active Agents', suffix: '+', current: 0 },
    { value: 48, label: 'Settlement Time', suffix: 'hrs', current: 0 }
  ]);

  slides: CarouselSlide[] = [
    {
      image: 'https://images.unsplash.com/photo-1625246333195-78d9c38ad449?w=800&h=600&fit=crop',
      title: 'Insurance Protection for Farmers',
      description: 'Comprehensive coverage for all types of crops against natural calamities and pest attacks'
    },
    {
      image: 'https://images.unsplash.com/photo-1574943320219-553eb213f72d?w=800&h=600&fit=crop',
      title: 'Smart Crop Monitoring',
      description: 'Advanced technology for real-time crop health assessment and risk management'
    },
    {
      image: 'https://images.unsplash.com/photo-1560493676-04071c5f467b?w=800&h=600&fit=crop',
      title: 'Fast Claim Processing',
      description: 'Quick approval and settlement with transparent tracking and timely payouts'
    },
    {
      image: 'images/agent-support.png',
      title: 'Dedicated Agent Support',
      description: 'Expert guidance through policy selection, documentation, and claim filing'
    }
  ];

  private router = inject(Router);

  ngOnInit(): void {
    this.startCarousel();
    this.animateCounters();
    this.setupScrollAnimations();
  }

  ngOnDestroy(): void {
    this.stopCarousel();
    if (this.animationFrameId) {
      cancelAnimationFrame(this.animationFrameId);
    }
  }

  startCarousel(): void {
    // Disabled auto-sliding as requested
    // this.intervalId = setInterval(() => {
    //   this.nextSlide();
    // }, 4000);
  }

  stopCarousel(): void {
    if (this.intervalId) {
      clearInterval(this.intervalId);
    }
  }

  nextSlide(): void {
    this.currentSlide.update(current =>
      current === 0 ? this.slides.length - 1 : current - 1
    );
  }

  prevSlide(): void {
    this.currentSlide.update(current =>
      current === this.slides.length - 1 ? 0 : current + 1
    );
  }

  goToSlide(index: number): void {
    this.currentSlide.set(index);
  }

  navigateToLogin(type: 'public' | 'internal'): void {
    console.log('Navigating to login with type:', type);
    this.router.navigate(['/login'], { queryParams: { type } });
  }

  navigateToRegister(): void {
    console.log('Navigating to register');
    this.router.navigate(['/register']);
  }

  // Animate counter numbers
  animateCounters(): void {
    const duration = 2000; // 2 seconds
    const startTime = Date.now();

    const animate = () => {
      const currentTime = Date.now();
      const elapsed = currentTime - startTime;
      const progress = Math.min(elapsed / duration, 1);

      // Easing function for smooth animation
      const easeOutQuart = 1 - Math.pow(1 - progress, 4);

      this.stats.update(currentStats =>
        currentStats.map(stat => ({
          ...stat,
          current: Math.floor(stat.value * easeOutQuart)
        }))
      );

      if (progress < 1) {
        this.animationFrameId = requestAnimationFrame(animate);
      }
    };

    this.animationFrameId = requestAnimationFrame(animate);
  }

  // Setup scroll animations
  setupScrollAnimations(): void {
    if (typeof window !== 'undefined' && 'IntersectionObserver' in window) {
      const observer = new IntersectionObserver(
        (entries) => {
          entries.forEach(entry => {
            if (entry.isIntersecting) {
              entry.target.classList.add('animate-in');
            }
          });
        },
        { threshold: 0.1 }
      );

      // Observe all animated elements
      setTimeout(() => {
        const elements = document.querySelectorAll('.animate-on-scroll');
        elements.forEach(el => observer.observe(el));
      }, 100);
    }
  }

  // Format number with suffix
  formatStat(stat: Stat): string {
    if (stat.suffix === 'Cr+') {
      return `₹${stat.current}${stat.suffix}`;
    }
    return `${stat.current.toLocaleString()}${stat.suffix}`;
  }
}
