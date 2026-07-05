import { Component, inject, signal, OnInit } from '@angular/core';
import { TrusteeService, TrusteeDashboard } from '../../../core/services/trustee.service';

@Component({
  selector: 'app-trustee-dashboard',
  imports: [],
  templateUrl: './trustee-dashboard.html',
  styleUrl: './trustee-dashboard.scss',
})
export class TrusteeDashboardComponent implements OnInit {
  private svc = inject(TrusteeService);

  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly data = signal<TrusteeDashboard | null>(null);

  ngOnInit(): void {
    this.svc.getDashboard().subscribe({
      next: (d) => { this.data.set(d); this.loading.set(false); },
      error: () => { this.error.set('Could not load dashboard.'); this.loading.set(false); },
    });
  }

  formatInr(v: number): string {
    return '₹ ' + new Intl.NumberFormat('en-IN', { maximumFractionDigits: 0 }).format(Math.round(v ?? 0));
  }
}
