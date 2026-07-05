import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE } from '../api.config';

export interface TrusteeDashboard {
  totalActiveUsers: number;
  platformLiquidity: number;
  unallocatedMoney: number;
  pendingContributions: number;
  pendingWithdrawalRequests: number;
  totalAssetManagers: number;
  totalAuditors: number;
  totalPool: number;
  currentPortfolioValue: number;
  trustLiabilities: number;
}

export interface AllocationItem {
  id: number;
  assetManagerId: number;
  assetManagerName: string;
  category: string;
  amount: number;
  status: string;
  createdAt: string;
}

export interface FundReport {
  id: number;
  period: string;
  totalPool: number;
  allocatedAmount: number;
  unallocatedAmount: number;
  trustLiabilities: number;
  currentPortfolioValue: number;
  reserve: number;
  realizedPnl: number;
  publishedAt: string;
}

@Injectable({ providedIn: 'root' })
export class TrusteeService {
  constructor(private http: HttpClient) {}

  getDashboard(): Observable<TrusteeDashboard> {
    return this.http.get<TrusteeDashboard>(`${API_BASE}/trustee/dashboard`);
  }

  getPendingContributions(): Observable<any[]> {
    return this.http.get<any[]>(`${API_BASE}/trustee/contributions/pending`);
  }

  decideContribution(id: number, approve: boolean): Observable<any> {
    return this.http.patch(`${API_BASE}/trustee/contributions/${id}/decide?approve=${approve}`, {});
  }

  getAllocations(): Observable<AllocationItem[]> {
    return this.http.get<AllocationItem[]>(`${API_BASE}/trustee/allocations`);
  }

  createAllocation(data: any): Observable<AllocationItem> {
    return this.http.post<AllocationItem>(`${API_BASE}/trustee/allocations`, data);
  }

  getPendingWithdrawals(): Observable<any[]> {
    return this.http.get<any[]>(`${API_BASE}/trustee/withdrawals/pending`);
  }

  decideWithdrawal(id: number, approve: boolean, note: string): Observable<any> {
    return this.http.patch(`${API_BASE}/trustee/withdrawals/${id}/decide?approve=${approve}&note=${encodeURIComponent(note)}`, {});
  }

  getFundReports(): Observable<FundReport[]> {
    return this.http.get<FundReport[]>(`${API_BASE}/trustee/fund-reports`);
  }

  publishFundReport(period: string): Observable<FundReport> {
    return this.http.post<FundReport>(`${API_BASE}/trustee/fund-reports`, { period });
  }
}
