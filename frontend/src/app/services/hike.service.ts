import { Injectable } from '@angular/core';
import {
  HttpClient,
  HttpParams
} from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Hike,
  BrowseHikesRequest,
  CreateHikeRequest,
  CancelHikeRequest
} from '../models/hike.model';

@Injectable({
  providedIn: 'root'
})
export class HikeService {

  constructor(private http: HttpClient) {}

  // CU01 - Browse Hikes
  browseHikes(
    filters: BrowseHikesRequest = {}
  ): Observable<Hike[]> {

    let params = new HttpParams();

    if (filters.trailName) {
      params = params.set('trailName', filters.trailName);
    }

    if (filters.date) {
      params = params.set('date', filters.date);
    }

    if (filters.difficulty) {
      params = params.set('difficulty', filters.difficulty);
    }

    return this.http.get<Hike[]>('/api/hikes', {
      params
    });
  }

  // CU02 - Create Hike
  createHike(
    request: CreateHikeRequest
  ): Observable<Hike> {

    return this.http.post<Hike>(
      '/api/organizer/hikes',
      request
    );
  }

  // CU03 - Cancel Hike
  cancelHike(
    hikeId: string,
    reason: string
  ): Observable<void> {

    const request: CancelHikeRequest = {
      hikeId: hikeId,
      cancelledBy: '',
      reason: reason
    };

    return this.http.post<void>(
      `/api/organizer/hikes/${hikeId}/cancel`,
      request
    );
  }

  // CU04 - Manual closing trigger
  closeExpiredHikes(): Observable<{ closedHikes: number }> {

    return this.http.post<{ closedHikes: number }>(
      '/api/admin/hikes/close-expired',
      {}
    );
  }
}