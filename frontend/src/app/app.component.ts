import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { AuthService } from './services/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent implements OnInit {

  title = 'frontend';

  auth = inject(AuthService);
  private router = inject(Router);

  logoutError = '';

  ngOnInit(): void {
    this.auth.loadCurrentUser().subscribe({
      error: () => {}
    });
  }

  logout(): void {
    this.logoutError = '';

    this.auth.logout().subscribe({
      next: () => {
        this.router.navigate(['/hikes']);
      },
      error: () => {
        this.logoutError = 'Deconnexion impossible. Reessayez.';
      }
    });
  }
}

