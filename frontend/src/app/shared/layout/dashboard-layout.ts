import { Component, inject, computed } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { Role } from '../../core/models/auth.models';

interface MenuItem {
  label: string;
  icon: string;
  route?: string;
  exact?: boolean;
  ready: boolean;
}

const MENUS: Record<Role, MenuItem[]> = {
  USER: [
    { label: 'Dashboard',           icon: 'grid_view',     route: '/app/user',                      exact: true, ready: true },
    { label: 'Profile Settings',    icon: 'person',        route: '/app/user/profile',                           ready: true },
    { label: 'Bank Details & KYC',  icon: 'account_balance', route: '/app/user/bank-kyc',                        ready: true },
    { label: 'Investment Goals',    icon: 'track_changes', route: '/app/user/goals',                             ready: true },
    { label: 'Withdrawal Request',  icon: 'outbox',        route: '/app/user/withdrawals',                       ready: true },
    { label: 'Transactions',        icon: 'receipt_long',  route: '/app/user/transactions',                      ready: true },
    { label: 'EPFO Portfolio',      icon: 'savings',                                                             ready: false },
    { label: 'Retirement Calculator', icon: 'calculate',   route: '/app/user/retirement-calculator',             ready: true },
    { label: 'Help & Support',      icon: 'help',          route: '/app/user/help',                              ready: true },
  ],
  ADMIN: [
    { label: 'Dashboard',           icon: 'grid_view',     route: '/app/admin',  exact: true, ready: true },
    { label: 'User & Role Mgmt',    icon: 'manage_accounts',                                  ready: false },
    { label: 'KYC Approvals',       icon: 'verified_user',                                    ready: false },
    { label: 'Investments',         icon: 'trending_up',                                      ready: false },
    { label: 'Transactions',        icon: 'receipt_long',                                     ready: false },
    { label: 'Audit Reports',       icon: 'fact_check',                                       ready: false },
    { label: 'Platform Stats',      icon: 'monitoring',                                       ready: false },
  ],
  TRUSTEE: [
    { label: 'Dashboard',           icon: 'grid_view',     route: '/app/trustee',              exact: true, ready: true },
    { label: 'Investment Oversight', icon: 'trending_up',                                               ready: false },
    { label: 'Contribution & Allocation', icon: 'account_tree', route: '/app/trustee/allocation',       ready: true },
    { label: 'Fund Reporting',      icon: 'summarize',     route: '/app/trustee/fund-reports',          ready: true },
    { label: 'Withdrawal Claims',   icon: 'gavel',         route: '/app/trustee/withdrawals',           ready: true },
  ],
  ASSET_MANAGER: [
    { label: 'Dashboard',           icon: 'grid_view',     route: '/app/asset-manager',        exact: true, ready: true },
    { label: 'Holdings & Positions', icon: 'candlestick_chart', route: '/app/asset-manager/holdings',   ready: true },
  ],
  AUDITOR: [
    { label: 'Dashboard',           icon: 'grid_view',     route: '/app/auditor',              exact: true, ready: true },
    { label: 'Audit Review Queue',  icon: 'fact_check',    route: '/app/auditor/review',                ready: true },
  ],
};

const ROLE_LABEL: Record<Role, string> = {
  USER: 'Member',
  ADMIN: 'Administrator',
  TRUSTEE: 'Trustee',
  ASSET_MANAGER: 'Asset Manager',
  AUDITOR: 'Auditor',
};

@Component({
  selector: 'app-dashboard-layout',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './dashboard-layout.html',
  styleUrl: './dashboard-layout.scss',
})
export class DashboardLayout {
  private auth = inject(AuthService);

  readonly user = computed(() => this.auth.currentUser());
  readonly menu = computed<MenuItem[]>(() => {
    const role = this.auth.role();
    return role ? MENUS[role] : [];
  });
  readonly roleLabel = computed(() => {
    const role = this.auth.role();
    return role ? ROLE_LABEL[role] : '';
  });
  readonly initials = computed(() => {
    const name = this.auth.currentUser()?.fullName ?? '';
    return name
      .split(' ')
      .filter(Boolean)
      .slice(0, 2)
      .map(w => w[0]?.toUpperCase())
      .join('');
  });

  bellOpen = false;

  /** Pending-action items shown in the bell dropdown. Populated on init. */
  readonly bellItems = computed(() => {
    const role = this.auth.role();
    if (!role) return [];
    // Static placeholder items per role — replaced by live data once
    // the NotificationService is wired in a future session.
    const items: { icon: string; text: string; route: string }[] = [];
    if (role === 'USER') {
      items.push({ icon: 'savings', text: 'Create or fund an investment goal', route: '/app/user/goals' });
      items.push({ icon: 'calculate', text: 'Check your retirement projection', route: '/app/user/retirement-calculator' });
    }
    if (role === 'TRUSTEE') {
      items.push({ icon: 'pending_actions', text: 'Review pending contributions', route: '/app/trustee/allocation' });
      items.push({ icon: 'outbox', text: 'Review withdrawal requests', route: '/app/trustee/withdrawals' });
    }
    if (role === 'AUDITOR') {
      items.push({ icon: 'rate_review', text: 'Reports waiting for audit review', route: '/app/auditor/review' });
    }
    if (role === 'ADMIN') {
      items.push({ icon: 'verified_user', text: 'KYC submissions pending review', route: '/app/admin/kyc' });
    }
    if (role === 'ASSET_MANAGER') {
      items.push({ icon: 'candlestick_chart', text: 'Submit your latest portfolio report', route: '/app/asset-manager/holdings' });
    }
    return items;
  });

  toggleBell(event: Event): void {
    event.stopPropagation();
    this.bellOpen = !this.bellOpen;
  }

  closeBell(): void {
    this.bellOpen = false;
  }

  logout(): void {
    this.auth.logout();
    location.href = '/login';
  }
}
