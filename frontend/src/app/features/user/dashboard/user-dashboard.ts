import { Component, inject, signal, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DecimalPipe } from '@angular/common';
import { UserService, UserDashboard as DashboardData } from '../../../core/services/user.service';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-user-dashboard',
  imports: [RouterLink, DecimalPipe],
  templateUrl: './user-dashboard.html',
  styleUrl: './user-dashboard.scss',
})
export class UserDashboard implements OnInit {
  private userSvc = inject(UserService);
  private auth = inject(AuthService);

  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly data = signal<DashboardData | null>(null);

  get userName() {
    return this.auth.currentUser()?.fullName ?? '';
  }

  ngOnInit(): void {
    this.userSvc.getDashboard().subscribe({
      next: (d) => { this.data.set(d); this.loading.set(false); },
      error: () => { this.error.set('Could not load dashboard data.'); this.loading.set(false); },
    });
  }

  formatInr(v: number): string {
    return '₹ ' + new Intl.NumberFormat('en-IN', { maximumFractionDigits: 0 }).format(Math.round(v ?? 0));
  }

  goalIcon(name: string): string {
    const n = name.toLowerCase();
    if (n.includes('retire')) return 'home';
    if (n.includes('vacation') || n.includes('travel')) return 'flight_takeoff';
    if (n.includes('education')) return 'school';
    if (n.includes('car')) return 'directions_car';
    return 'savings';
  }
}
