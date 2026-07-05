import { Component, inject, signal, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AssetManagerService, HoldingItem } from '../../../core/services/asset-manager.service';

@Component({
  selector: 'app-holdings-positions',
  imports: [FormsModule],
  templateUrl: './holdings-positions.html',
  styleUrl: './holdings-positions.scss',
})
export class HoldingsPositions implements OnInit {
  private svc = inject(AssetManagerService);

  readonly holdings = signal<HoldingItem[]>([]);
  readonly allocations = signal<any[]>([]);
  readonly loading = signal(true);
  readonly showForm = signal(false);
  readonly saving = signal(false);
  readonly success = signal<string | null>(null);
  readonly error = signal<string | null>(null);

  period = new Date().toISOString().substring(0, 7);
  holdingRows: any[] = [];
  readonly categories = ['EQUITY', 'GOVERNMENT_BONDS', 'COMPANY', 'OTHER'];

  ngOnInit(): void {
    this.svc.getHoldings().subscribe(h => { this.holdings.set(h); this.loading.set(false); });
    this.svc.getAllocations().subscribe(a => this.allocations.set(a));
  }

  addHolding(): void {
    this.holdingRows.push({
      assetName: '', category: 'EQUITY', allocationId: this.allocations()[0]?.id ?? 0,
      quantity: 0, buyPrice: 0, currentPrice: 0, action: 'BUY',
    });
  }

  removeHolding(i: number): void { this.holdingRows.splice(i, 1); }

  submitReport(): void {
    if (!this.period || this.holdingRows.length === 0) {
      this.error.set('Add at least one holding and set the reporting period.');
      return;
    }
    this.saving.set(true);
    this.svc.submitReport({ period: this.period, holdings: this.holdingRows }).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.showForm.set(false);
        this.holdingRows = [];
        this.success.set(`Report for ${r.period} submitted for audit review.`);
        this.svc.getHoldings().subscribe(h => this.holdings.set(h));
        setTimeout(() => this.success.set(null), 5000);
      },
      error: (e) => { this.saving.set(false); this.error.set(e?.error?.message ?? 'Could not submit report.'); },
    });
  }

  formatInr(v: number): string {
    return '₹ ' + new Intl.NumberFormat('en-IN', { maximumFractionDigits: 0 }).format(Math.round(v ?? 0));
  }
}
