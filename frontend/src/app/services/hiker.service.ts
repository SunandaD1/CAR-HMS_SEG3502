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

export interface HikerProfile {
  hikerId: string;
  email: string;
  firstNames: string;
  lastName: string;
  phone: string;
  address: string;
  emergencyContactName: string;
  emergencyContactPhone: string;
  skillLevel: string;
  membershipStatus: string;
  isOrganizer: boolean;
}

@Injectable({ providedIn: 'root' })
export class HikerService {

  private http = inject(HttpClient);

  register(request: RegisterHikerRequest) {
    return this.http.post<Hiker>(
      '/api/hikers/register', request
    );
  }

  getProfile() {
    return this.http.get<HikerProfile>(
      '/api/hikers/profile'
    );
  }

  updateProfile(profile: HikerProfile) {
    const {
      hikerId, firstNames, lastName, phone, address,
      emergencyContactName, emergencyContactPhone, skillLevel
    } = profile;

    return this.http.patch<Hiker>(
      '/api/hikers/profile',
      {
        hikerId, firstNames, lastName, phone, address,
        emergencyContactName, emergencyContactPhone, skillLevel,
        actorId: hikerId, email: null
      }
    );
  }

  getAllHikers() {
    return this.http.get<Hiker[]>('/api/admin/hikers');
  }

  updateByAdministrator(
    hikerId: string,
    request: object
  ) {
    return this.http.patch<Hiker>(
      `/api/admin/hikers/${encodeURIComponent(hikerId)}`,
      { ...request, hikerId, administratorId: '' }
    );
  }
}
