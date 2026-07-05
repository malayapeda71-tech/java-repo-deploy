import { Component, inject, signal, OnInit } from '@angular/core';
import { TrusteeService, AllocationItem } from '../../../core/services/trustee.service';

interface AssetManagerSummary {
  id: number;
  name: string;
  allocated: number;
  portfolioValue: number;
  pnl: number;
  mandates: number;
}

@Component({
  selector: 'app-investment-oversight',
  imports: [],
  templateUrl: './investment-oversight.html',
  styleUrl: './investment-oversight.scss',
})
export class InvestmentOversight implements OnInit {
  private svc = inject(TrusteeService);

  readonly loading = signal(true);
  readonly allocations = signal<AllocationItem[]>([]);
  readonly assetManagers = signal<AssetManagerSummary[]>([]);

  totalAllocated = 0;

  ngOnInit(): void {
    this.svc.getAllocations().subscribe({
      next: (allocs) => {
        this.allocations.set(allocs);

        const map = new Map<number, AssetManagerSummary>();
        for (const a of allocs) {
          const existing = map.get(a.assetManagerId);
          if (existing) {
            existing.allocated += Number(a.amount);
            existing.mandates++;
          } else {
            map.set(a.assetManagerId, {
              id: a.assetManagerId,
              name: a.assetManagerName,
              allocated: Number(a.amount),
              portfolioValue: 0,
              pnl: 0,
              mandates: 1,
            });
          }
        }
        this.assetManagers.set(Array.from(map.values()));
        this.totalAllocated = allocs.reduce((s, a) => s + Number(a.amount), 0);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  formatInr(v: number): string {
    return '₹ ' + new Intl.NumberFormat('en-IN', { maximumFractionDigits: 0 }).format(Math.round(v ?? 0));
  }

  formatDate(iso: string): string {
    if (!iso) return '—';
    return new Date(iso).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
  }
}
