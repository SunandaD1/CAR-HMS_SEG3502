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
        this.errorMessage = 'Impossible de charger les randonnées.';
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
}