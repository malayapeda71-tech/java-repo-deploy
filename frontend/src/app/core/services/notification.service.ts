import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API_BASE } from '../api.config';
import { AuthService } from './auth.service';

export interface NotificationItem {
  icon: string;
  message: string;
  route?: string;
  color?: 'green' | 'warn' | 'info';
}

/**
 * Aggregates pending-action counts from the backend for the logged-in role
 * and exposes them as a reactive notification list for the topbar bell.
 */
@Injectable({ providedIn: 'root' })
export class NotificationService {
  private http = inject(HttpClient);
  private auth = inject(AuthService);

  readonly notifications = signal<NotificationItem[]>([]);
  readonly count = signal(0);

  load(): void {
    const role = this.auth.role();
    if (!role) return;

    const items: NotificationItem[] = [];

    if (role === 'USER') {
      this.http.get<any>(`${API_BASE}/user/dashboard`).subscribe({
        next: (d) => {
          if (d.totalPrincipalInvested === 0) {
            items.push({ icon: 'savings', message: 'Create your first investment goal', route: '/app/user/goals', color: 'info' });
          }
          if (d.activeGoals > 0) {
            items.push({ icon: 'check_circle', message: `${d.activeGoals} active goal(s) growing`, color: 'green' });
          }
          this.notifications.set(items);
          this.count.set(items.length);
        },
        error: () => {},
      });
    }

    if (role === 'TRUSTEE') {
      this.http.get<any>(`${API_BASE}/trustee/dashboard`).subscribe({
        next: (d) => {
          if (d.pendingContributions > 0) {
            items.push({ icon: 'pending_actions', message: `${d.pendingContributions} contribution(s) awaiting approval`, route: '/app/trustee/allocation', color: 'warn' });
          }
          if (d.pendingWithdrawalRequests > 0) {
            items.push({ icon: 'outbox', message: `${d.pendingWithdrawalRequests} withdrawal request(s) pending`, route: '/app/trustee/withdrawals', color: 'warn' });
          }
          this.notifications.set(items);
          this.count.set(items.length);
        },
        error: () => {},
      });
    }

    if (role === 'AUDITOR') {
      this.http.get<any>(`${API_BASE}/auditor/dashboard`).subscribe({
        next: (d) => {
          if (d.pendingStatements > 0) {
            items.push({ icon: 'rate_review', message: `${d.pendingStatements} report(s) pending review`, route: '/app/auditor/review', color: 'warn' });
          }
          if (d.activeFlaggedReports > 0) {
            items.push({ icon: 'flag', message: `${d.activeFlaggedReports} flagged report(s)`, color: 'warn' });
          }
          this.notifications.set(items);
          this.count.set(items.length);
        },
        error: () => {},
      });
    }

    if (role === 'ADMIN') {
      this.http.get<any>(`${API_BASE}/admin/stats`).subscribe({
        next: (s) => {
          if (s.pendingKyc > 0) {
            items.push({ icon: 'verified_user', message: `${s.pendingKyc} KYC submission(s) need review`, route: '/app/admin/kyc', color: 'warn' });
          }
          this.notifications.set(items);
          this.count.set(items.length);
        },
        error: () => {},
      });
    }
  }
}
