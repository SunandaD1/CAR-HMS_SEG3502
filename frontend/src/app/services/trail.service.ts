import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Trail } from '../models/trail.model';

@Injectable({
  providedIn: 'root'
})
export class TrailService {

  constructor(private http: HttpClient) {}

  getTrails(): Observable<Trail[]> {
    return this.http.get<Trail[]>(
      '/api/organizer/trails'
    );
  }
}