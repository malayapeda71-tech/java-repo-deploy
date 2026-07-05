import { Component, inject, signal, OnInit } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { TrusteeService, AllocationItem } from '../../../core/services/trustee.service';
import { UserService } from '../../../core/services/user.service';
import { HttpClient } from '@angular/common/http';
import { API_BASE } from '../../../core/api.config';

@Component({
  selector: 'app-allocation-manager',
  imports: [ReactiveFormsModule, DatePipe],
  templateUrl: './allocation-manager.html',
  styleUrl: './allocation-manager.scss',
})
export class AllocationManager implements OnInit {
  private svc = inject(TrusteeService);
  private http = inject(HttpClient);
  private fb = inject(FormBuilder);

  readonly allocations = signal<AllocationItem[]>([]);
  readonly assetManagers = signal<any[]>([]);
  readonly pendingContribs = signal<any[]>([]);
  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);
  readonly success = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    assetManagerId: [0, [Validators.required, Validators.min(1)]],
    category: ['EQUITY', Validators.required],
    amount: [0, [Validators.required, Validators.min(1)]],
  });

  readonly categories = ['EQUITY', 'GOVERNMENT_BONDS', 'COMPANY', 'OTHER'];

  ngOnInit(): void {
    this.svc.getAllocations().subscribe(a => this.allocations.set(a));
    this.svc.getPendingContributions().subscribe(c => this.pendingContribs.set(c));
    this.http.get<any[]>(`${API_BASE}/me`).subscribe(); // keep auth warm

    // Load asset managers list
    this.http.get<any[]>(`${API_BASE}/trustee/asset-managers`).subscribe({
      next: (m) => { this.assetManagers.set(m); this.loading.set(false); },
      error: () => {
        // Fallback: derive from existing allocations
        const seen = new Map<number, any>();
        this.allocations().forEach(a => seen.set(a.assetManagerId, { id: a.assetManagerId, fullName: a.assetManagerName }));
        this.assetManagers.set(Array.from(seen.values()));
        this.loading.set(false);
      },
    });
  }

  allocate(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.saving.set(true);
    this.svc.createAllocation(this.form.getRawValue()).subscribe({
      next: (a) => {
        this.allocations.update(l => [a, ...l]);
        this.saving.set(false);
        this.success.set('Allocation created successfully.');
        this.form.reset({ category: 'EQUITY' });
        setTimeout(() => this.success.set(null), 4000);
      },
      error: (e) => { this.saving.set(false); this.error.set(e?.error?.message ?? 'Could not create allocation.'); },
    });
  }

  decideContrib(id: number, approve: boolean): void {
    this.svc.decideContribution(id, approve).subscribe({
      next: (c) => this.pendingContribs.update(l => l.map(x => x.id === id ? c : x).filter(x => x.status === 'PENDING_APPROVAL')),
    });
  }

  formatInr(v: number): string {
    return '₹ ' + new Intl.NumberFormat('en-IN', { maximumFractionDigits: 0 }).format(Math.round(v ?? 0));
  }
}
