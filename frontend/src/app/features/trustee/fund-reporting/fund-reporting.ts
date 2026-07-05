import { Component, inject, signal, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { TrusteeService, FundReport } from '../../../core/services/trustee.service';

@Component({
  selector: 'app-fund-reporting',
  imports: [FormsModule, DatePipe],
  templateUrl: './fund-reporting.html',
  styleUrl: './fund-reporting.scss',
})
export class FundReporting implements OnInit {
  private svc = inject(TrusteeService);

  readonly reports = signal<FundReport[]>([]);
  readonly loading = signal(true);
  readonly showForm = signal(false);
  readonly publishing = signal(false);
  readonly success = signal<string | null>(null);
  readonly error = signal<string | null>(null);

  period = new Date().toISOString().substring(0, 7); // "YYYY-MM"

  ngOnInit(): void {
    this.svc.getFundReports().subscribe({
      next: (r) => { this.reports.set(r); this.loading.set(false); },
      error: () => this.loading.set(false),
    });
  }

  publish(): void {
    if (!this.period) return;
    this.publishing.set(true);
    this.svc.publishFundReport(this.period).subscribe({
      next: (r) => {
        this.reports.update(l => [r, ...l]);
        this.publishing.set(false);
        this.showForm.set(false);
        this.success.set(`Fund report for ${r.period} published successfully.`);
        setTimeout(() => this.success.set(null), 5000);
      },
      error: (e) => { this.publishing.set(false); this.error.set(e?.error?.message ?? 'Could not publish report.'); },
    });
  }

  formatInr(v: number): string {
    return '₹ ' + new Intl.NumberFormat('en-IN', { maximumFractionDigits: 0 }).format(Math.round(v ?? 0));
  }
}
