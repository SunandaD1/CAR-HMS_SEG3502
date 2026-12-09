import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-reminders',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './reminders.component.html',
  styleUrls: ['./reminders.component.css']
})
export class RemindersComponent {

  private http = inject(HttpClient);

  loading = false;
  message = '';
  error = '';

  runReminders(): void {

    this.loading = true;
    this.message = '';
    this.error = '';

    this.http.post<{ sentCount: number }>(
      '/api/admin/reminders/run', {}
    ).subscribe({
      next: result => {
        this.message = `${result.sentCount} rappel(s) envoye(s).`;
        this.loading = false;
      },
      error: () => {
        this.error = 'Impossible de declencher les rappels.';
        this.loading = false;
      }
    });
  }
}
