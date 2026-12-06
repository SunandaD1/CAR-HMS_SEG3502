import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { CreateHikeRequest } from '../../models/hike.model';
import { Trail } from '../../models/trail.model';
import { HikeService } from '../../services/hike.service';
import { TrailService } from '../../services/trail.service';

@Component({
  selector: 'app-create-hike',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './create-hike.component.html',
  styleUrl: './create-hike.component.css'
})
export class CreateHikeComponent implements OnInit {

  trails: Trail[] = [];

  request: CreateHikeRequest = {
    organizerId: '',
    title: '',
    description: '',
    trailId: '',
    startDateTime: '',
    durationMinutes: 60,
    registrationDeadline: '',
    capacity: 10
  };

  loading = false;
  errorMessage = '';

  constructor(
    private hikeService: HikeService,
    private trailService: TrailService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.trailService.getTrails().subscribe({
      next: (trails) => {
        this.trails = trails;
      },
      error: () => {
        this.errorMessage =
          'Impossible de charger les sentiers. Vérifiez votre connexion.';
      }
    });
  }

  createHike(): void {
    this.errorMessage = '';

    if (
      new Date(this.request.registrationDeadline) >=
      new Date(this.request.startDateTime)
    ) {
      this.errorMessage =
        "La date limite d'inscription doit précéder le départ.";
      return;
    }

    if (new Date(this.request.startDateTime) <= new Date()) {
      this.errorMessage =
        'La randonnée doit avoir lieu dans le futur.';
      return;
    }

    this.loading = true;

    this.hikeService.createHike(this.request).subscribe({
      next: () => {
        this.loading = false;
        this.router.navigate(['/hikes']);
      },
      error: (error) => {
        this.loading = false;

        this.errorMessage =
          error.error?.message ||
          'Impossible de créer la randonnée.';
      }
    });
  }
}