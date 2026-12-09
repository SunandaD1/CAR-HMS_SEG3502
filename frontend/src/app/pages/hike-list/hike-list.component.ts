import {
  Component,
  OnInit,
  DestroyRef,
  inject
} from '@angular/core';

import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AuthService } from '../../services/auth.service';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { Hike, BrowseHikesRequest } from '../../models/hike.model';
import { HikeService } from '../../services/hike.service';
import { Registration } from '../../models/registration.model';
import { RegistrationService } from '../../services/registration.service';

@Component({
  selector: 'app-hike-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './hike-list.component.html',
  styleUrl: './hike-list.component.css'
})
export class HikeListComponent implements OnInit {

  hikes: Hike[] = [];

  // CU05 and CU06
  registrations: Registration[] = [];
  isHiker = false;
  registrationLoading = false;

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

  private destroyRef = inject(DestroyRef);

  constructor(
    private hikeService: HikeService,
    private registrationService: RegistrationService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.authService.user$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(user => {

        this.currentUserId = user?.userId ?? '';

        this.isOrganizer =
          user?.roles.includes('ROLE_ORGANIZER') ?? false;

        this.isHiker =
          user?.roles.includes('ROLE_HIKER') ?? false;

        this.registrations = [];

        this.loadHikes();
        this.loadRegistrations();

      });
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

  // Retrieve current user's registrations
  loadRegistrations(): void {
    if (!this.isHiker) {
      this.registrations = [];
      return;
    }

    this.registrationService.getMyRegistrations().subscribe({
      next: (registrations) => {
        this.registrations = registrations;
      },
      error: () => {
        this.errorMessage =
          'Impossible de charger vos inscriptions.';
      }
    });
  }

  getRegistration(hikeId: string): Registration | undefined {
    return this.registrations.find(
      registration =>
        registration.hikeId === hikeId &&
        registration.status !== 'CANCELLED'
    );
  }

  // CU05 - Sign Up for Hike
  canSignUp(hike: Hike): boolean {
    return this.isHiker &&
      (hike.status === 'OPEN' || hike.status === 'FULL') &&
      !this.getRegistration(hike.hikeId);
  }

  signUp(hike: Hike): void {
    if (!this.canSignUp(hike) || this.registrationLoading) {
      return;
    }

    this.registrationLoading = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.registrationService.signUp(hike.hikeId).subscribe({
      next: (registration) => {
        this.registrationLoading = false;
        this.registrations.push(registration);

        if (registration.status === 'WAITLISTED') {
          this.successMessage =
            "Vous avez été ajouté à la liste d'attente.";
        } else {
          this.successMessage =
            'Votre inscription est confirmée.';
        }

        this.loadHikes();
        this.loadRegistrations();
      },
      error: (error) => {
        this.registrationLoading = false;
        this.errorMessage =
          error.error?.message ||
          "Impossible de compléter l'inscription.";
      }
    });
  }

  // CU06 - Cancel Sign-Up
  cancelRegistration(registration: Registration): void {
    if (!this.isHiker || this.registrationLoading) {
      return;
    }

    const confirmed = window.confirm(
      'Voulez-vous vraiment annuler votre inscription ?'
    );

    if (!confirmed) {
      return;
    }

    this.registrationLoading = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.registrationService.cancelSignUp(
      registration.registrationId
    ).subscribe({
      next: () => {
        this.registrationLoading = false;

        this.registrations = this.registrations.filter(
          item =>
            item.registrationId !== registration.registrationId
        );

        this.successMessage =
          'Votre inscription a été annulée.';

        this.loadHikes();
        this.loadRegistrations();
      },
      error: (error) => {
        this.registrationLoading = false;
        this.errorMessage =
          error.error?.message ||
          "Impossible d'annuler votre inscription.";
      }
    });
  }

  registrationStatusLabel(status: string): string {
    switch (status) {
      case 'CONFIRMED':
        return 'Inscription confirmée';
      case 'WAITLISTED':
        return "Sur la liste d'attente";
      case 'CANCELLED':
        return 'Inscription annulée';
      default:
        return status;
    }
  }

}