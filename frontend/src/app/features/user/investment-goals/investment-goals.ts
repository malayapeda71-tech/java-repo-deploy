import { Component, inject, signal, OnInit } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { DecimalPipe, DatePipe } from '@angular/common';
import { UserService, InvestmentGoal } from '../../../core/services/user.service';

@Component({
  selector: 'app-investment-goals',
  imports: [ReactiveFormsModule, DecimalPipe, DatePipe],
  templateUrl: './investment-goals.html',
  styleUrl: './investment-goals.scss',
})
export class InvestmentGoals implements OnInit {
  private svc = inject(UserService);
  private fb = inject(FormBuilder);

  readonly goals = signal<InvestmentGoal[]>([]);
  readonly loading = signal(true);
  readonly showForm = signal(false);
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);
  readonly success = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    name: ['', Validators.required],
    targetAmount: [0, [Validators.required, Validators.min(1)]],
    promisedRate: [7.5, [Validators.required, Validators.min(7), Validators.max(8)]],
    tenureYears: [5, [Validators.required, Validators.min(1)]],
    goalType: ['SIP', Validators.required],
    monthlySip: [0],
    initialLumpSum: [0],
  });

  get goalType() { return this.form.get('goalType')?.value; }

  ngOnInit(): void {
    this.loadGoals();
  }

  private loadGoals(): void {
    this.svc.getGoals().subscribe({
      next: (g) => { this.goals.set(g); this.loading.set(false); },
      error: () => this.loading.set(false),
    });
  }

  createGoal(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.saving.set(true);
    this.error.set(null);
    this.svc.createGoal(this.form.getRawValue()).subscribe({
      next: (g) => {
        this.goals.update(list => [g, ...list]);
        this.saving.set(false);
        this.showForm.set(false);
        this.success.set(`Goal "${g.name}" created successfully.`);
        this.form.reset({ promisedRate: 7.5, tenureYears: 5, goalType: 'SIP' });
        setTimeout(() => this.success.set(null), 4000);
      },
      error: (e) => {
        this.saving.set(false);
        this.error.set(e?.error?.message ?? 'Could not create goal. Please try again.');
      },
    });
  }

  formatInr(v: number): string {
    return '₹ ' + new Intl.NumberFormat('en-IN', { maximumFractionDigits: 0 }).format(Math.round(v ?? 0));
  }
}
