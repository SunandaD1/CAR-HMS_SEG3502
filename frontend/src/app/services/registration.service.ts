import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Registration } from '../models/registration.model';

@Injectable({
  providedIn: 'root'
})
export class RegistrationService {

  constructor(private http: HttpClient) {}

  // CU05 - Sign Up for Hike
  signUp(hikeId: string): Observable<Registration> {

    return this.http.post<Registration>(
      `/api/hikes/${hikeId}/registrations`,
      {}
    );
  }

  // CU06 - Cancel Sign-Up
  cancelSignUp(registrationId: string): Observable<void> {

    return this.http.delete<void>(
      `/api/registrations/${registrationId}`
    );
  }

  getMyRegistrations(): Observable<Registration[]> {

    return this.http.get<Registration[]>(
      '/api/registrations/me'
    );
  }

}