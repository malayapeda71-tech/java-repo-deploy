import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE } from '../api.config';

export interface AssetManagerDashboard {
  allocatedCapital: number;
  currentPortfolioValue: number;
  netProfitLoss: number;
  assetClassBreakup: Array<{ category: string; marketValue: number; pct: number }>;
  assignedMandates: Array<{ id: number; category: string; amount: number; status: string; createdAt: string }>;
}

export interface HoldingItem {
  id: number;
  allocationId: number;
  assetName: string;
  category: string;
  quantity: number;
  buyPrice: number;
  currentPrice: number;
  investmentCost: number;
  currentMarketValue: number;
  profitLoss: number;
  action: string;
  updatedAt: string;
}

export interface AssetReport {
  id: number;
  period: string;
  status: string;
  submittedAt: string;
  holdings: HoldingItem[];
}

@Injectable({ providedIn: 'root' })
export class AssetManagerService {
  constructor(private http: HttpClient) {}

  getDashboard(): Observable<AssetManagerDashboard> {
    return this.http.get<AssetManagerDashboard>(`${API_BASE}/asset-manager/dashboard`);
  }

  getHoldings(): Observable<HoldingItem[]> {
    return this.http.get<HoldingItem[]>(`${API_BASE}/asset-manager/holdings`);
  }

  getAllocations(): Observable<any[]> {
    return this.http.get<any[]>(`${API_BASE}/asset-manager/allocations`);
  }

  getReports(): Observable<AssetReport[]> {
    return this.http.get<AssetReport[]>(`${API_BASE}/asset-manager/reports`);
  }

  submitReport(data: any): Observable<AssetReport> {
    return this.http.post<AssetReport>(`${API_BASE}/asset-manager/reports`, data);
  }
}
