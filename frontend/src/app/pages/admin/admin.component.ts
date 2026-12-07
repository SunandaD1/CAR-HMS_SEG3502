import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  HikerService,
  Hiker
} from '../../services/hiker.service';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin.component.html',
  styleUrl: './admin.component.css'
})
export class AdminComponent implements OnInit {

  private service = inject(HikerService);

  hikers: Hiker[] = [];
  selectedId = '';
  membershipStatus = 'ACTIVE';
  certificateNumber = '';
  certificationIssueDate = '';
  certificationExpiryDate = '';
  organizerLevel = 'BEGINNER';
  assignCertification = false;

  message = '';
  error = '';
  saving = false;

  ngOnInit(): void {
    this.loadHikers();
  }

  loadHikers(): void {
    this.service.getAllHikers().subscribe({
      next: hikers => this.hikers = hikers,
      error: () => this.error = 'Liste inaccessible.'
    });
  }

  selectHiker(): void {
    const hiker = this.hikers.find(
      h => h.hikerId === this.selectedId
    );

    if (hiker) {
      this.membershipStatus = hiker.membershipStatus;
    }

    this.assignCertification = false;
    this.certificateNumber = '';
    this.certificationIssueDate = '';
    this.certificationExpiryDate = '';
    this.organizerLevel = 'BEGINNER';
    this.message = '';
    this.error = '';
  }

  save(): void {
    if (!this.selectedId || this.saving) return;

    this.message = '';
    this.error = '';
    this.saving = true;

    const request = {
      membershipStatus: this.membershipStatus,
      ...(this.assignCertification ? {
        certificateNumber: this.certificateNumber,
        certificationIssueDate: this.certificationIssueDate,
        certificationExpiryDate: this.certificationExpiryDate,
        organizerLevel: this.organizerLevel
      } : {})
    };

    this.service.updateByAdministrator(
      this.selectedId, request
    ).subscribe({
      next: () => {
        this.saving = false;
        this.message = 'Randonneur mis a jour avec succes.';
        this.loadHikers();
      },
      error: () => {
        this.saving = false;
        this.error = 'Modification impossible.';
      }
    });
  }
}
