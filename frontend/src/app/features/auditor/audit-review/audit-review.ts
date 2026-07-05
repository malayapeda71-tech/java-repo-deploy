import { Component, inject, signal, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { AuditorService } from '../../../core/services/auditor.service';

@Component({
  selector: 'app-audit-review',
  imports: [FormsModule, DatePipe],
  templateUrl: './audit-review.html',
  styleUrl: './audit-review.scss',
})
export class AuditReview implements OnInit {
  private svc = inject(AuditorService);

  readonly reports = signal<any[]>([]);
  readonly loading = signal(true);
  readonly reviewingId = signal<number | null>(null);
  readonly success = signal<string | null>(null);
  readonly error = signal<string | null>(null);
  findings = '';

  ngOnInit(): void {
    this.svc.getPendingReports().subscribe({
      next: r => { this.reports.set(r); this.loading.set(false); },
      error: () => this.loading.set(false),
    });
  }

  review(reportId: number, decision: 'APPROVED' | 'FLAGGED'): void {
    if (decision === 'FLAGGED' && !this.findings.trim()) {
      this.error.set('Findings are required when flagging a report.');
      return;
    }
    this.svc.reviewReport({ reportId, decision, findings: this.findings }).subscribe({
      next: () => {
        this.reports.update(l => l.filter(r => r.id !== reportId));
        this.reviewingId.set(null);
        this.success.set(decision === 'APPROVED' ? 'Report approved.' : 'Report flagged and sent to trustee.');
        setTimeout(() => this.success.set(null), 4000);
      },
      error: e => this.error.set(e?.error?.message ?? 'Could not process review.'),
    });
  }

  formatInr(v: number): string {
    return '₹ ' + new Intl.NumberFormat('en-IN', { maximumFractionDigits: 0 }).format(Math.round(v ?? 0));
  }
}
