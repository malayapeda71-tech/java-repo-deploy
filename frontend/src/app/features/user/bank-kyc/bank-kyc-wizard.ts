import { Component, inject, signal, OnInit } from '@angular/core';
import { ReactiveFormsModule, FormBuilder } from '@angular/forms';
import { UserService } from '../../../core/services/user.service';

type Step = 1 | 2 | 3 | 4;

@Component({
  selector: 'app-bank-kyc-wizard',
  imports: [ReactiveFormsModule],
  templateUrl: './bank-kyc-wizard.html',
  styleUrl: './bank-kyc-wizard.scss',
})
export class BankKycWizard implements OnInit {
  private svc = inject(UserService);
  private fb = inject(FormBuilder);

  readonly step = signal<Step>(1);
  readonly saving = signal(false);
  readonly saved = signal(false);
  readonly error = signal<string | null>(null);
  readonly kycStatus = signal<string>('NOT_SUBMITTED');

  readonly steps = [
    { num: 1, label: 'Link Bank Account', icon: 'account_balance' },
    { num: 2, label: 'Identity Verification', icon: 'badge' },
    { num: 3, label: 'Nominee Details', icon: 'people' },
    { num: 4, label: 'FATCA & Regulatory', icon: 'policy' },
  ];

  readonly form = this.fb.nonNullable.group({
    // Step 1 – Bank
    bankName: [''],
    accountNumber: [''],
    ifscCode: [''],
    accountHolderName: [''],
    // Step 2 – Identity
    aadhaarNo: [''],
    panCard: [''],
    // Step 3 – Nominee
    nomineeName: [''],
    nomineeRelationship: [''],
    nomineeDob: [''],
    // Step 4 – FATCA
    usPersonFatca: [false],
    taxResidencyCountry: ['India'],
    foreignTaxId: [''],
  });

  ngOnInit(): void {
    this.svc.getBankKyc().subscribe({
      next: (d) => {
        if (d) {
          this.form.patchValue(d);
          this.kycStatus.set(d.verificationStatus);
        }
      },
      error: () => {/* no existing data – ok */},
    });
  }

  next(): void {
    if (this.step() < 4) this.step.set((this.step() + 1) as Step);
    else this.submit();
  }

  back(): void {
    if (this.step() > 1) this.step.set((this.step() - 1) as Step);
  }

  submit(): void {
    this.saving.set(true);
    this.error.set(null);
    this.svc.submitBankKyc(this.form.getRawValue()).subscribe({
      next: (d) => {
        this.saving.set(false);
        this.saved.set(true);
        this.kycStatus.set(d.verificationStatus);
      },
      error: () => {
        this.saving.set(false);
        this.error.set('Could not submit KYC details. Please try again.');
      },
    });
  }
}
