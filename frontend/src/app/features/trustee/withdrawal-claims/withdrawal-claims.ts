import { Component, inject, signal, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { TrusteeService } from '../../../core/services/trustee.service';

@Component({
  selector: 'app-withdrawal-claims',
  imports: [FormsModule, DatePipe],
  templateUrl: './withdrawal-claims.html',
  styleUrl: './withdrawal-claims.scss',
})
export class WithdrawalClaims implements OnInit {
  private svc = inject(TrusteeService);

  readonly claims = signal<any[]>([]);
  readonly loading = signal(true);
  readonly decidingId = signal<number | null>(null);
  readonly success = signal<string | null>(null);
  readonly error = signal<string | null>(null);
  noteText = '';

  ngOnInit(): void {
    this.svc.getPendingWithdrawals().subscribe({
      next: (c) => { this.claims.set(c); this.loading.set(false); },
      error: () => this.loading.set(false),
    });
  }

  decide(id: number, approve: boolean): void {
    this.svc.decideWithdrawal(id, approve, this.noteText).subscribe({
      next: () => {
        this.claims.update(l => l.filter(c => c.id !== id));
        this.decidingId.set(null);
        this.success.set(approve ? 'Withdrawal approved.' : 'Withdrawal rejected.');
        setTimeout(() => this.success.set(null), 4000);
      },
      error: (e) => this.error.set(e?.error?.message ?? 'Could not process decision.'),
    });
  }

  formatInr(v: number): string {
    return '₹ ' + new Intl.NumberFormat('en-IN', { maximumFractionDigits: 0 }).format(Math.round(v ?? 0));
  }
}
