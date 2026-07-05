import { Component, inject, signal, OnInit } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { UserService } from '../../../core/services/user.service';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-profile-settings',
  imports: [ReactiveFormsModule],
  templateUrl: './profile-settings.html',
  styleUrl: './profile-settings.scss',
})
export class ProfileSettings implements OnInit {
  private svc = inject(UserService);
  private auth = inject(AuthService);
  private fb = inject(FormBuilder);

  readonly saving = signal(false);
  readonly loading = signal(true);
  readonly success = signal(false);
  readonly error = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    mobile: [''],
    maritalStatus: [''],
    numDependents: [0],
    nationality: [''],
    addressLine1: [''],
    addressLine2: [''],
    city: [''],
    state: [''],
    country: [''],
    postalCode: [''],
  });

  readonly user = this.auth.currentUser;

  ngOnInit(): void {
    this.svc.getProfile().subscribe({
      next: (p) => {
        this.form.patchValue(p);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  submit(): void {
    this.saving.set(true);
    this.success.set(false);
    this.error.set(null);
    this.svc.updateProfile(this.form.getRawValue()).subscribe({
      next: () => { this.saving.set(false); this.success.set(true); },
      error: () => { this.saving.set(false); this.error.set('Could not save profile. Please try again.'); },
    });
  }
}
