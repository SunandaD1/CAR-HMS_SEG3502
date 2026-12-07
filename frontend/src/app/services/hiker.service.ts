import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface RegisterHikerRequest {
  invitationCode: string;
  email: string;
  password: string;
  firstNames: string;
  lastName: string;
  phone: string;
  address: string;
  birthDate: string;
  emergencyContactName: string;
  emergencyContactPhone: string;
  skillLevel: string;
  waiverAccepted: boolean;
  guardianName?: string;
}

export interface Hiker {
  hikerId: string;
  email: string;
  fullName: string;
  skillLevel: string;
  membershipStatus: string;
  isOrganizer: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class HikerService {

  private http = inject(HttpClient);

  register(request: RegisterHikerRequest) {
    return this.http.post<Hiker>(
      '/api/hikers/register',
      request
    );
  }
}
