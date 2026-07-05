import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE } from '../api.config';

export interface ProfileData {
  id: number;
  userId: number;
  fullName: string;
  email: string;
  mobile: string;
  maritalStatus: string;
  numDependents: number;
  nationality: string;
  addressLine1: string;
  addressLine2: string;
  city: string;
  state: string;
  country: string;
  postalCode: string;
}

export interface BankKycData {
  id: number;
  userId: number;
  aadhaarNo: string;
  panCard: string;
  bankName: string;
  accountNumber: string;
  ifscCode: string;
  accountHolderName: string;
  nomineeName: string;
  nomineeRelationship: string;
  nomineeDob: string;
  usPersonFatca: boolean;
  taxResidencyCountry: string;
  foreignTaxId: string;
  verificationStatus: string;
}

export interface InvestmentGoal {
  id: number;
  name: string;
  targetAmount: number;
  promisedRate: number;
  tenureYears: number;
  goalType: string;
  monthlySip: number;
  startDate: string;
  maturityDate: string;
  lockInMonths: number;
  principalInvested: number;
  accruedValue: number;
  status: string;
  progressPct: number;
}

export interface Contribution {
  id: number;
  goalId: number;
  goalName: string;
  amount: number;
  contributionType: string;
  status: string;
  createdAt: string;
  decidedAt: string;
  requiresApproval: boolean;
}

export interface Transaction {
  id: number;
  transactionType: string;
  amount: number;
  balanceAfter: number;
  reference: string;
  goalId: number;
  goalName: string;
  createdAt: string;
}

export interface WithdrawalRequest {
  id: number;
  goalId: number;
  goalName: string;
  requestedAmount: number;
  scope: string;
  premature: boolean;
  penalty: number;
  status: string;
  trusteeNote: string;
  requestedAt: string;
  decidedAt: string;
}

export interface UserDashboard {
  totalPortfolioValue: number;
  totalPrincipalInvested: number;
  totalReturns: number;
  activeGoals: number;
  totalGoals: number;
  goalTrackers: Array<{
    goalId: number;
    name: string;
    targetAmount: number;
    accruedValue: number;
    progressPct: number;
    yearsLeft: number;
    status: string;
  }>;
}

@Injectable({ providedIn: 'root' })
export class UserService {
  constructor(private http: HttpClient) {}

  getDashboard(): Observable<UserDashboard> {
    return this.http.get<UserDashboard>(`${API_BASE}/user/dashboard`);
  }

  getProfile(): Observable<ProfileData> {
    return this.http.get<ProfileData>(`${API_BASE}/user/profile`);
  }

  updateProfile(data: Partial<ProfileData>): Observable<ProfileData> {
    return this.http.put<ProfileData>(`${API_BASE}/user/profile`, data);
  }

  getBankKyc(): Observable<BankKycData> {
    return this.http.get<BankKycData>(`${API_BASE}/user/bank-kyc`);
  }

  submitBankKyc(data: Partial<BankKycData>): Observable<BankKycData> {
    return this.http.post<BankKycData>(`${API_BASE}/user/bank-kyc`, data);
  }

  getGoals(): Observable<InvestmentGoal[]> {
    return this.http.get<InvestmentGoal[]>(`${API_BASE}/user/goals`);
  }

  createGoal(data: any): Observable<InvestmentGoal> {
    return this.http.post<InvestmentGoal>(`${API_BASE}/user/goals`, data);
  }

  contribute(data: any): Observable<Contribution> {
    return this.http.post<Contribution>(`${API_BASE}/user/contributions`, data);
  }

  getContributions(): Observable<Contribution[]> {
    return this.http.get<Contribution[]>(`${API_BASE}/user/contributions`);
  }

  getTransactions(): Observable<Transaction[]> {
    return this.http.get<Transaction[]>(`${API_BASE}/user/transactions`);
  }

  raiseWithdrawal(data: any): Observable<WithdrawalRequest> {
    return this.http.post<WithdrawalRequest>(`${API_BASE}/user/withdrawals`, data);
  }

  getWithdrawals(): Observable<WithdrawalRequest[]> {
    return this.http.get<WithdrawalRequest[]>(`${API_BASE}/user/withdrawals`);
  }
}
