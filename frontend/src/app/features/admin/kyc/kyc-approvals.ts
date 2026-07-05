import { Component, inject, signal, OnInit } from '@angular/core';
import { AdminService } from '../../../core/services/admin.service';

@Component({
  selector: 'app-kyc-approvals',
  imports: [],
  templateUrl: './kyc-approvals.html',
  styleUrl: './kyc-approvals.scss',
})
export class KycApprovals implements OnInit {
  private svc = inject(AdminService);

  readonly queue = signal<any[]>([]);
  readonly loading = signal(true);
  readonly success = signal<string | null>(null);
  readonly error = signal<string | null>(null);

  ngOnInit(): void {
    this.svc.getPendingKyc().subscribe({
      next: q => { this.queue.set(q); this.loading.set(false); },
      error: () => this.loading.set(false),
    });
  }

  decide(userId: number, status: 'VERIFIED' | 'REJECTED'): void {
    this.svc.updateKycStatus(userId, status).subscribe({
      next: () => {
        this.queue.update(l => l.filter(k => k.userId !== userId));
        this.success.set(`KYC ${status === 'VERIFIED' ? 'verified' : 'rejected'} for user #${userId}.`);
        setTimeout(() => this.success.set(null), 4000);
      },
      error: e => this.error.set(e?.error?.message ?? 'Could not process decision.'),
    });
  }

  /** Masks all but the last N characters for sensitive fields. */
  mask(value: string | null, showLast: number): string {
    if (!value) return '—';
    if (value.length <= showLast) return value;
    return '*'.repeat(value.length - showLast) + value.slice(-showLast);
  }
}
