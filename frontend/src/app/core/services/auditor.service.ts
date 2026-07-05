import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE } from '../api.config';

export interface AuditorDashboard {
  totalAuditedReports: number;
  pendingStatements: number;
  activeFlaggedReports: number;
  pendingReconciliations: number;
}

@Injectable({ providedIn: 'root' })
export class AuditorService {
  constructor(private http: HttpClient) {}

  getDashboard(): Observable<AuditorDashboard> {
    return this.http.get<AuditorDashboard>(`${API_BASE}/auditor/dashboard`);
  }

  getPendingReports(): Observable<any[]> {
    return this.http.get<any[]>(`${API_BASE}/auditor/reports/pending`);
  }

  reviewReport(data: { reportId: number; decision: 'APPROVED' | 'FLAGGED'; findings?: string }): Observable<any> {
    return this.http.post(`${API_BASE}/auditor/review`, data);
  }
}
