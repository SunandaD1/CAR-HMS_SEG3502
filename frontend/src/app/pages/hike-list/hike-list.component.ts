import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { Hike, BrowseHikesRequest } from '../../models/hike.model';
import { HikeService } from '../../services/hike.service';

@Component({
  selector: 'app-hike-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './hike-list.component.html',
  styleUrl: './hike-list.component.css'
})
export class HikeListComponent implements OnInit {

  hikes: Hike[] = [];

  filters: BrowseHikesRequest = {
    trailName: '',
    date: '',
    difficulty: ''
  };

  loading = false;
  errorMessage = '';
  successMessage = '';

  selectedHike: Hike | null = null;
  cancellationReason = '';
  cancelling = false;

  // To be connected to the authentication service
  isOrganizer = false;
  currentUserId = '';

  constructor(private hikeService: HikeService) {}

  ngOnInit(): void {
    this.loadHikes();
  }

  loadHikes(): void {
    this.loading = true;
    this.errorMessage = '';

    this.hikeService.browseHikes(this.filters).subscribe({
      next: (hikes) => {
        this.hikes = hikes;
        this.loading = false;
      },
      error: () => {
        this.errorMessage =
          'Impossible de charger les randonnées.';
        this.loading = false;
      }
    });
  }

  resetFilters(): void {
    this.filters = {
      trailName: '',
      date: '',
      difficulty: ''
    };

    this.loadHikes();
  }

  availableSpots(hike: Hike): number {
    return Math.max(0, hike.capacity - hike.confirmedCount);
  }

  // CU03 - Cancel Hike

  canCancel(hike: Hike): boolean {
    return this.isOrganizer &&
      hike.organizerId === this.currentUserId &&
      hike.status === 'OPEN';
  }

  openCancellation(hike: Hike): void {
    this.selectedHike = hike;
    this.cancellationReason = '';
    this.errorMessage = '';
    this.successMessage = '';
  }

  closeCancellation(): void {
    this.selectedHike = null;
    this.cancellationReason = '';
  }

  confirmCancellation(): void {
    if (!this.selectedHike ||
        !this.cancellationReason.trim() ||
        !this.canCancel(this.selectedHike)) {
      return;
    }

    this.cancelling = true;

    this.hikeService.cancelHike(
      this.selectedHike.hikeId,
      this.cancellationReason.trim()
    ).subscribe({
      next: () => {
        this.cancelling = false;
        this.closeCancellation();

        this.successMessage =
          'La randonnée a été annulée avec succès.';

        this.loadHikes();
      },
      error: (error) => {
        this.cancelling = false;

        this.errorMessage =
          error.error?.message ||
          "Impossible d'annuler la randonnée.";
      }
    });
  }

  // CU04 - Display hike status

  statusLabel(status: string): string {
    switch (status) {
      case 'OPEN':
        return 'Ouverte';
      case 'FULL':
        return 'Complète';
      case 'CLOSED':
        return 'Fermée';
      case 'CANCELLED':
        return 'Annulée';
      default:
        return status;
    }
  }
}