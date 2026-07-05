import { Component, inject, signal, OnInit } from '@angular/core';
import { AssetManagerService, AssetManagerDashboard } from '../../../core/services/asset-manager.service';

@Component({
  selector: 'app-am-dashboard',
  imports: [],
  templateUrl: './am-dashboard.html',
  styleUrl: './am-dashboard.scss',
})
export class AmDashboard implements OnInit {
  private svc = inject(AssetManagerService);
  readonly data = signal<AssetManagerDashboard | null>(null);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);

  ngOnInit(): void {
    this.svc.getDashboard().subscribe({
      next: d => { this.data.set(d); this.loading.set(false); },
      error: () => { this.error.set('Could not load dashboard.'); this.loading.set(false); },
    });
  }

  formatInr(v: number): string {
    return '₹ ' + new Intl.NumberFormat('en-IN', { maximumFractionDigits: 0 }).format(Math.round(v ?? 0));
  }
}
