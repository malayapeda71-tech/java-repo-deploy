import { Component, inject, signal, computed, OnInit } from '@angular/core';
import { DatePipe } from '@angular/common';
import { UserService, Transaction } from '../../../core/services/user.service';

@Component({
  selector: 'app-transactions',
  imports: [DatePipe],
  templateUrl: './transactions.html',
  styleUrl: './transactions.scss',
})
export class Transactions implements OnInit {
  private svc = inject(UserService);

  readonly txns = signal<Transaction[]>([]);
  readonly loading = signal(true);
  readonly filter = signal<string>('ALL');

  readonly filtered = computed(() => {
    const f = this.filter();
    return f === 'ALL' ? this.txns() : this.txns().filter(t => t.transactionType === f);
  });

  readonly filters = ['ALL', 'DEPOSIT', 'SIP', 'INTEREST', 'WITHDRAWAL', 'PENALTY'];

  ngOnInit(): void {
    this.svc.getTransactions().subscribe({
      next: (t) => { this.txns.set(t); this.loading.set(false); },
      error: () => this.loading.set(false),
    });
  }

  formatInr(v: number): string {
    return '₹ ' + new Intl.NumberFormat('en-IN', { maximumFractionDigits: 0 }).format(Math.round(v ?? 0));
  }

  typeIcon(t: string): string {
    const m: Record<string, string> = {
      DEPOSIT: 'south_west', SIP: 'repeat', INTEREST: 'trending_up',
      WITHDRAWAL: 'north_east', PENALTY: 'warning',
    };
    return m[t] ?? 'swap_horiz';
  }

  isCredit(t: string): boolean {
    return ['DEPOSIT', 'SIP', 'INTEREST'].includes(t);
  }
}
