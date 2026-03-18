import { Routes } from '@angular/router';
import { authGuard } from './guards/auth.guard';
import { roleGuard } from './guards/role.guard';
import { navigationGuard } from './guards/navigation.guard';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./pages/landing/landing.component').then(m => m.LandingComponent)
  },
  {
    path: 'login',
    loadComponent: () => import('./pages/login/login.component').then(m => m.LoginComponent)
  },
  {
    path: 'register',
    loadComponent: () => import('./pages/register/register.component').then(m => m.RegisterComponent)
  },
  {
    path: 'features',
    loadComponent: () => import('./pages/features/features.component').then(m => m.FeaturesComponent)
  },
  {
    path: 'policies',
    loadComponent: () => import('./pages/policies/policies.component').then(m => m.PoliciesComponent)
  },
  {
    path: 'contact',
    loadComponent: () => import('./pages/contact/contact.component').then(m => m.ContactComponent)
  },
  {
    path: 'admin/dashboard',
    loadComponent: () => import('./pages/admin-dashboard/admin-dashboard').then(m => m.AdminDashboard),
    canActivate: [roleGuard],
    canDeactivate: [navigationGuard],
    data: { roles: ['ADMIN'] }
  },
  {
    path: 'admin/add-officer',
    loadComponent: () => import('./pages/admin-dashboard/components/officer-registration-form/officer-registration-form').then(m => m.OfficerRegistrationForm),
    canActivate: [roleGuard],
    canDeactivate: [navigationGuard],
    data: { roles: ['ADMIN'] }
  },
  {
    path: 'admin/policy/new',
    loadComponent: () => import('./pages/admin-dashboard/components/policy-management-form/policy-management-form').then(m => m.PolicyManagementForm),
    canActivate: [roleGuard],
    canDeactivate: [navigationGuard],
    data: { roles: ['ADMIN'] }
  },
  {
    path: 'agent/dashboard',
    loadComponent: () => import('./pages/agent-dashboard/agent-dashboard').then(m => m.AgentDashboard),
    canActivate: [roleGuard],
    canDeactivate: [navigationGuard],
    data: { roles: ['AGENT'] }
  },
  {
    path: 'agent/farmer/new',
    loadComponent: () => import('./pages/agent-dashboard/components/farmer-form/farmer-form').then(m => m.FarmerForm),
    canActivate: [roleGuard],
    canDeactivate: [navigationGuard],
    data: { roles: ['AGENT'] }
  },
  {
    path: 'agent/policy/new',
    loadComponent: () => import('./pages/agent-dashboard/components/policy-form/policy-form').then(m => m.PolicyForm),
    canActivate: [roleGuard],
    canDeactivate: [navigationGuard],
    data: { roles: ['AGENT', 'FARMER'] }
  },
  {
    path: 'agent/policy/new/:farmerId',
    loadComponent: () => import('./pages/agent-dashboard/components/policy-form/policy-form').then(m => m.PolicyForm),
    canActivate: [roleGuard],
    canDeactivate: [navigationGuard],
    data: { roles: ['AGENT', 'FARMER'] }
  },
  {
    path: 'agent/claim/new',
    loadComponent: () => import('./pages/agent-dashboard/components/claim-form/claim-form').then(m => m.ClaimForm),
    canActivate: [roleGuard],
    canDeactivate: [navigationGuard],
    data: { roles: ['AGENT', 'FARMER'] }
  },
  {
    path: 'agent/claim/new/:subId',
    loadComponent: () => import('./pages/agent-dashboard/components/claim-form/claim-form').then(m => m.ClaimForm),
    canActivate: [roleGuard],
    canDeactivate: [navigationGuard],
    data: { roles: ['AGENT', 'FARMER'] }
  },
  {
    path: 'officer/dashboard',
    loadComponent: () => import('./pages/claim-officer-dashboard/claim-officer-dashboard').then(m => m.ClaimOfficerDashboard),
    canActivate: [roleGuard],
    canDeactivate: [navigationGuard],
    data: { roles: ['CLAIM_OFFICER'] }
  },
  {
    path: 'farmer/dashboard',
    loadComponent: () => import('./pages/farmer-dashboard/farmer-dashboard').then(m => m.FarmerDashboard),
    canActivate: [roleGuard],
    canDeactivate: [navigationGuard],
    data: { roles: ['FARMER', 'AGENT'] }
  },
  {
    path: 'farmer/dashboard/:id',
    loadComponent: () => import('./pages/farmer-dashboard/farmer-dashboard').then(m => m.FarmerDashboard),
    canActivate: [roleGuard],
    canDeactivate: [navigationGuard],
    data: { roles: ['AGENT'] }
  },
  {
    path: 'unauthorized',
    loadComponent: () => import('./pages/unauthorized/unauthorized.component').then(m => m.UnauthorizedComponent)
  },
  {
    path: '**',
    redirectTo: ''
  }
];
