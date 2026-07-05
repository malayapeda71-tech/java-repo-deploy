import { Component, inject, signal, computed, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AdminService, AdminUser } from '../../../core/services/admin.service';

@Component({
  selector: 'app-user-management',
  imports: [FormsModule],
  templateUrl: './user-management.html',
  styleUrl: './user-management.scss',
})
export class UserManagement implements OnInit {
  private svc = inject(AdminService);

  readonly users = signal<AdminUser[]>([]);
  readonly loading = signal(true);
  readonly success = signal<string | null>(null);
  readonly error = signal<string | null>(null);
  readonly roleFilter = signal<string>('ALL');

  readonly roleFilters = ['ALL', 'USER', 'TRUSTEE', 'ASSET_MANAGER', 'AUDITOR', 'ADMIN'];
  searchQuery = '';

  readonly filtered = computed(() => {
    let list = this.users();
    const r = this.roleFilter();
    if (r !== 'ALL') list = list.filter(u => u.role === r);
    const q = this.searchQuery.toLowerCase().trim();
    if (q) list = list.filter(u =>
      u.fullName.toLowerCase().includes(q) || u.email.toLowerCase().includes(q));
    return list;
  });

  ngOnInit(): void {
    this.svc.listUsers().subscribe({
      next: u => { this.users.set(u); this.loading.set(false); },
      error: () => this.loading.set(false),
    });
  }

  toggleEnabled(user: AdminUser): void {
    const newState = !user.enabled;
    this.svc.setUserEnabled(user.id, newState).subscribe({
      next: () => {
        this.users.update(list => list.map(u => u.id === user.id ? { ...u, enabled: newState } : u));
        this.success.set(`${user.fullName} has been ${newState ? 'enabled' : 'disabled'}.`);
        setTimeout(() => this.success.set(null), 3500);
      },
      error: e => this.error.set(e?.error?.message ?? 'Could not update user.'),
    });
  }

  kycClass(status: string): string {
    return 'kyc-' + status.toLowerCase().replace('_', '_');
  }
}
