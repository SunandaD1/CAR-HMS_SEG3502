import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  HikerService,
  HikerProfile
} from '../../services/hiker.service';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.css'
})
export class ProfileComponent implements OnInit {

  private service = inject(HikerService);

  profile: HikerProfile | null = null;
  message = '';
  error = '';
  saving = false;

  ngOnInit(): void {
    this.service.getProfile().subscribe({
      next: profile => this.profile = profile,
      error: () => this.error = 'Profil inaccessible.'
    });
  }

  save(): void {
    if (!this.profile || this.saving) return;

    this.message = '';
    this.error = '';
    this.saving = true;

    this.service.updateProfile(this.profile).subscribe({
      next: () => {
        this.saving = false;
        this.message = 'Profil mis a jour avec succes.';
      },
      error: err => {
        this.saving = false;
        this.error = `Modification impossible (HTTP ${err.status}). ${err.error?.error || "Verifiez les informations."}`;
      }
    });
  }
}
