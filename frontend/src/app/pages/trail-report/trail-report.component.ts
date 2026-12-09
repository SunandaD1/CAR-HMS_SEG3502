import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { Trail } from '../../models/trail.model';

interface TrailUsageReport {
  trailId: string;
  trailName: string;
  startDate: string;
  endDate: string;
  totalHikes: number;
  totalParticipants: number;
  cancelledHikes: number;
}

@Component({
  selector: 'app-trail-report',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './trail-report.component.html',
  styleUrls: ['./trail-report.component.css']
})
export class TrailReportComponent implements OnInit {

  private http = inject(HttpClient);

  trails: Trail[] = [];
  trailId = '';
  startDate = '';
  endDate = '';

  report: TrailUsageReport | null = null;
  loading = false;
  error = '';

  ngOnInit(): void {
    this.http.get<Trail[]>('/api/admin/trails').subscribe({
      next: trails => this.trails = trails,
      error: () => {
        this.error = 'Impossible de charger les sentiers.';
      }
    });
  }

  generateReport(): void {

    this.error = '';
    this.report = null;

    if (!this.trailId || !this.startDate || !this.endDate) {
      this.error = 'Veuillez remplir tous les champs.';
      return;
    }

    if (this.endDate < this.startDate) {
      this.error = 'La periode selectionnee est invalide.';
      return;
    }

    this.loading = true;

    this.http.get<TrailUsageReport>(
      '/api/admin/reports/trail-usage',
      {
        params: {
          trailId: this.trailId,
          startDate: this.startDate,
          endDate: this.endDate
        }
      }
    ).subscribe({
      next: report => {
        this.report = report;
        this.loading = false;
      },
      error: () => {
        this.error = 'Impossible de generer le rapport.';
        this.loading = false;
      }
    });
  }
}
