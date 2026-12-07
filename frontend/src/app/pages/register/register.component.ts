import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import {
  HikerService,
  RegisterHikerRequest
} from '../../services/hiker.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './register.component.html',
  styleUrl: './register.component.css'
})
export class RegisterComponent {

  private hikerService = inject(HikerService);
  private router = inject(Router);

  loading = false;
  error = '';

  form: RegisterHikerRequest = {
    invitationCode: '',
    email: '',
    password: '',
    firstNames: '',
    lastName: '',
    phone: '',
    address: '',
    birthDate: '',
    emergencyContactName: '',
    emergencyContactPhone: '',
    skillLevel: 'BEGINNER',
    waiverAccepted: false,
    guardianName: ''
  };

  register(): void {

    this.error = '';
    this.loading = true;

    this.hikerService.register({
      ...this.form,
      guardianName: this.form.guardianName || undefined
    }).subscribe({
      next: () => {
        this.loading = false;
        this.router.navigate(['/login']);
      },
      error: () => {
        this.loading = false;
        this.error = 'Inscription impossible. Verifiez les informations et le code invitation.';
      }
    });
  }
}
