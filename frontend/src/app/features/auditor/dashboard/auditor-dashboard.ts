import { Component, inject, signal, OnInit } from '@angular/core';
import { AuditorService, AuditorDashboard } from '../../../core/services/auditor.service';

@Component({
  selector: 'app-auditor-dashboard',
  imports: [],
  templateUrl: './auditor-dashboard.html',
  styleUrl: './auditor-dashboard.scss',
})
export class AuditorDashboardComponent implements OnInit {
  private svc = inject(AuditorService);
  readonly data = signal<AuditorDashboard | null>(null);
  readonly loading = signal(true);

  ngOnInit(): void {
    this.svc.getDashboard().subscribe(d => { this.data.set(d); this.loading.set(false); });
  }
}
