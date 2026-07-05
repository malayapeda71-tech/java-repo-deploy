import { Component, inject, signal, OnInit } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { UserService, WithdrawalRequest, InvestmentGoal } from '../../../core/services/user.service';

@Component({
  selector: 'app-withdrawal-request',
  imports: [ReactiveFormsModule, DatePipe],
  templateUrl: './withdrawal-request.html',
  styleUrl: './withdrawal-request.scss',
})
export class WithdrawalRequestPage implements OnInit {
  private svc = inject(UserService);
  private fb = inject(FormBuilder);

  readonly goals = signal<InvestmentGoal[]>([]);
  readonly withdrawals = signal<WithdrawalRequest[]>([]);
  readonly loading = signal(true);
  readonly showForm = signal(false);
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);
  readonly success = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    goalId: ['', Validators.required],
    requestedAmount: [0, [Validators.required, Validators.min(1)]],
    scope: ['PARTIAL', Validators.required],
  });

  readonly selectedGoal = signal<InvestmentGoal | null>(null);

  ngOnInit(): void {
    this.svc.getGoals().subscribe(g => this.goals.set(g.filter(x => x.status === 'ACTIVE')));
    this.svc.getWithdrawals().subscribe({
      next: (w) => { this.withdrawals.set(w); this.loading.set(false); },
      error: () => this.loading.set(false),
    });
  }

  onGoalChange(id: string): void {
    const g = this.goals().find(x => x.id === +id);
    this.selectedGoal.set(g ?? null);
    if (g && this.form.value.scope === 'FULL') {
      this.form.patchValue({ requestedAmount: g.accruedValue });
    }
  }

  onScopeChange(scope: string): void {
    const g = this.selectedGoal();
    if (scope === 'FULL' && g) {
      this.form.patchValue({ requestedAmount: g.accruedValue });
    }
  }

  submit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.saving.set(true);
    this.error.set(null);
    const raw = this.form.getRawValue();
    this.svc.raiseWithdrawal({ ...raw, goalId: +raw.goalId }).subscribe({
      next: (w) => {
        this.withdrawals.update(list => [w, ...list]);
        this.saving.set(false);
        this.showForm.set(false);
        this.success.set('Withdrawal request submitted. Pending trustee approval.');
        this.form.reset({ scope: 'PARTIAL' });
        this.selectedGoal.set(null);
        setTimeout(() => this.success.set(null), 5000);
      },
      error: (e) => {
        this.saving.set(false);
        this.error.set(e?.error?.message ?? 'Could not submit request. Check lock-in period.');
      },
    });
  }

  statusClass(s: string): string {
    if (s === 'APPROVED') return 'approved';
    if (s === 'REJECTED') return 'rejected';
    return 'pending';
  }

  formatInr(v: number): string {
    return '₹ ' + new Intl.NumberFormat('en-IN', { maximumFractionDigits: 0 }).format(Math.round(v ?? 0));
  }
}
