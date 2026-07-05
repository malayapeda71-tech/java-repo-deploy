import { Component, inject, signal, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { AuthService } from '../../core/services/auth.service';
import { API_BASE } from '../../core/api.config';
import { Role } from '../../core/models/auth.models';

interface MeResponse {
  id: number;
  fullName: string;
  email: string;
  role: Role;
  kycStatus: string;
}

/** Route segment used to call the backend's role-protected dashboard endpoint. */
const ROLE_API: Record<Role, string> = {
  USER: 'user',
  ADMIN: 'admin',
  TRUSTEE: 'trustee',
  ASSET_MANAGER: 'asset-manager',
  AUDITOR: 'auditor',
};

const ROLE_LABEL: Record<Role, string> = {
  USER: 'Member',
  ADMIN: 'Administrator',
  TRUSTEE: 'Trustee',
  ASSET_MANAGER: 'Asset Manager',
  AUDITOR: 'Auditor',
};

@Component({
  selector: 'app-dashboard-home',
  imports: [],
  templateUrl: './dashboard-home.html',
  styleUrl: './dashboard-home.scss',
})
export class DashboardHome implements OnInit {
  private http = inject(HttpClient);
  private auth = inject(AuthService);

  readonly me = signal<MeResponse | null>(null);
  readonly serverMessage = signal<string | null>(null);
  readonly error = signal<string | null>(null);

  get user() {
    return this.auth.currentUser();
  }

  get roleLabel(): string {
    const r = this.auth.role();
    return r ? ROLE_LABEL[r] : '';
  }

  ngOnInit(): void {
    // Prove the JWT works: any authenticated role can read /api/me.
    this.http.get<MeResponse>(`${API_BASE}/me`).subscribe({
      next: (res) => this.me.set(res),
      error: () => this.error.set('Could not load your profile from the server.'),
    });

    // Prove role-based access: only this role can read its own dashboard endpoint.
    const role = this.auth.role();
    if (role) {
      this.http
        .get<{ module: string; message: string }>(`${API_BASE}/${ROLE_API[role]}/dashboard`)
        .subscribe({
          next: (res) => this.serverMessage.set(res.message),
          error: () => this.serverMessage.set('(role endpoint not reachable)'),
        });
    }
  }
}
