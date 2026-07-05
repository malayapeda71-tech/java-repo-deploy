import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';
import { homeRedirectGuard } from './core/guards/home-redirect.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'login' },

  {
    path: 'login',
    loadComponent: () => import('./features/auth/login/login').then(m => m.Login),
  },
  {
    path: 'register',
    loadComponent: () => import('./features/auth/register/register').then(m => m.Register),
  },

  {
    path: 'app',
    canActivate: [authGuard],
    loadComponent: () => import('./shared/layout/dashboard-layout').then(m => m.DashboardLayout),
    children: [
      { path: '', pathMatch: 'full', canActivate: [homeRedirectGuard], children: [] },

      // ── USER ────────────────────────────────────────────────
      {
        path: 'user',
        canActivate: [roleGuard],
        data: { roles: ['USER'] },
        loadComponent: () =>
          import('./features/user/dashboard/user-dashboard').then(m => m.UserDashboard),
      },
      {
        path: 'user/profile',
        canActivate: [roleGuard],
        data: { roles: ['USER'] },
        loadComponent: () =>
          import('./features/user/profile/profile-settings').then(m => m.ProfileSettings),
      },
      {
        path: 'user/bank-kyc',
        canActivate: [roleGuard],
        data: { roles: ['USER'] },
        loadComponent: () =>
          import('./features/user/bank-kyc/bank-kyc-wizard').then(m => m.BankKycWizard),
      },
      {
        path: 'user/goals',
        canActivate: [roleGuard],
        data: { roles: ['USER'] },
        loadComponent: () =>
          import('./features/user/investment-goals/investment-goals').then(m => m.InvestmentGoals),
      },
      {
        path: 'user/withdrawals',
        canActivate: [roleGuard],
        data: { roles: ['USER'] },
        loadComponent: () =>
          import('./features/user/withdrawal/withdrawal-request').then(m => m.WithdrawalRequestPage),
      },
      {
        path: 'user/transactions',
        canActivate: [roleGuard],
        data: { roles: ['USER'] },
        loadComponent: () =>
          import('./features/user/transactions/transactions').then(m => m.Transactions),
      },
      {
        path: 'user/retirement-calculator',
        canActivate: [roleGuard],
        data: { roles: ['USER'] },
        loadComponent: () =>
          import('./features/user/retirement-calculator/retirement-calculator').then(
            m => m.RetirementCalculator),
      },
      {
        path: 'user/help',
        canActivate: [roleGuard],
        data: { roles: ['USER'] },
        loadComponent: () =>
          import('./features/user/help/help-support').then(m => m.HelpSupport),
      },
      {
        path: 'user/epfo',
        canActivate: [roleGuard],
        data: { roles: ['USER'] },
        loadComponent: () =>
          import('./features/user/epfo/epfo-portfolio').then(m => m.EpfoPortfolio),
      },

      // ── ADMIN ───────────────────────────────────────────────
      {
        path: 'admin',
        canActivate: [roleGuard],
        data: { roles: ['ADMIN'] },
        loadComponent: () =>
          import('./features/admin/dashboard/admin-dashboard').then(m => m.AdminDashboard),
      },
      {
        path: 'admin/users',
        canActivate: [roleGuard],
        data: { roles: ['ADMIN'] },
        loadComponent: () =>
          import('./features/admin/users/user-management').then(m => m.UserManagement),
      },
      {
        path: 'admin/kyc',
        canActivate: [roleGuard],
        data: { roles: ['ADMIN'] },
        loadComponent: () =>
          import('./features/admin/kyc/kyc-approvals').then(m => m.KycApprovals),
      },

      // ── TRUSTEE ─────────────────────────────────────────────
      {
        path: 'trustee',
        canActivate: [roleGuard],
        data: { roles: ['TRUSTEE'] },
        loadComponent: () =>
          import('./features/trustee/dashboard/trustee-dashboard').then(
            m => m.TrusteeDashboardComponent),
      },
      {
        path: 'trustee/allocation',
        canActivate: [roleGuard],
        data: { roles: ['TRUSTEE'] },
        loadComponent: () =>
          import('./features/trustee/allocation/allocation-manager').then(
            m => m.AllocationManager),
      },
      {
        path: 'trustee/fund-reports',
        canActivate: [roleGuard],
        data: { roles: ['TRUSTEE'] },
        loadComponent: () =>
          import('./features/trustee/fund-reporting/fund-reporting').then(m => m.FundReporting),
      },
      {
        path: 'trustee/withdrawals',
        canActivate: [roleGuard],
        data: { roles: ['TRUSTEE'] },
        loadComponent: () =>
          import('./features/trustee/withdrawal-claims/withdrawal-claims').then(
            m => m.WithdrawalClaims),
      },
      {
        path: 'trustee/oversight',
        canActivate: [roleGuard],
        data: { roles: ['TRUSTEE'] },
        loadComponent: () =>
          import('./features/trustee/investment-oversight/investment-oversight').then(
            m => m.InvestmentOversight),
      },

      // ── ASSET MANAGER ────────────────────────────────────────
      {
        path: 'asset-manager',
        canActivate: [roleGuard],
        data: { roles: ['ASSET_MANAGER'] },
        loadComponent: () =>
          import('./features/asset-manager/dashboard/am-dashboard').then(m => m.AmDashboard),
      },
      {
        path: 'asset-manager/holdings',
        canActivate: [roleGuard],
        data: { roles: ['ASSET_MANAGER'] },
        loadComponent: () =>
          import('./features/asset-manager/holdings/holdings-positions').then(
            m => m.HoldingsPositions),
      },

      // ── AUDITOR ──────────────────────────────────────────────
      {
        path: 'auditor',
        canActivate: [roleGuard],
        data: { roles: ['AUDITOR'] },
        loadComponent: () =>
          import('./features/auditor/dashboard/auditor-dashboard').then(
            m => m.AuditorDashboardComponent),
      },
      {
        path: 'auditor/review',
        canActivate: [roleGuard],
        data: { roles: ['AUDITOR'] },
        loadComponent: () =>
          import('./features/auditor/audit-review/audit-review').then(m => m.AuditReview),
      },
    ],
  },

  { path: '**', redirectTo: 'login' },
];
