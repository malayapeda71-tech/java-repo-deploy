import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE } from '../api.config';

export interface PlatformStats {
  totalUsers: number;
  totalTrustees: number;
  totalAssetManagers: number;
  totalAuditors: number;
  totalGoals: number;
  pendingKyc: number;
}

export interface AdminUser {
  id: number;
  fullName: string;
  email: string;
  role: string;
  kycStatus: string;
  enabled: boolean;
}

@Injectable({ providedIn: 'root' })
export class AdminService {
  constructor(private http: HttpClient) {}

  getStats(): Observable<PlatformStats> {
    return this.http.get<PlatformStats>(`${API_BASE}/admin/stats`);
  }

  listUsers(): Observable<AdminUser[]> {
    return this.http.get<AdminUser[]>(`${API_BASE}/admin/users`);
  }

  setUserEnabled(id: number, enabled: boolean): Observable<any> {
    return this.http.patch(`${API_BASE}/admin/users/${id}/enabled?enabled=${enabled}`, {});
  }

  getPendingKyc(): Observable<any[]> {
    return this.http.get<any[]>(`${API_BASE}/admin/kyc/pending`);
  }

  updateKycStatus(userId: number, status: 'VERIFIED' | 'REJECTED'): Observable<any> {
    return this.http.patch(`${API_BASE}/admin/kyc/${userId}/status?status=${status}`, {});
  }
}
