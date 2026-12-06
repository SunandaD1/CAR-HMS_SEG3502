export interface Hike {
  hikeId: string;
  title: string;
  trailId: string;
  startDateTime: string;
  registrationDeadline: string;
  capacity: number;
  confirmedCount: number;
  status: string;
  difficulty: string;
  organizerId: string;
  matchesSkillLevel: boolean;
}

export interface BrowseHikesRequest {
  trailName?: string;
  date?: string;
  difficulty?: string;
}

export interface CreateHikeRequest {
  organizerId: string;
  title: string;
  description: string;
  trailId: string;
  startDateTime: string;
  durationMinutes: number;
  registrationDeadline: string;
  capacity: number;
}

export interface CancelHikeRequest {
  hikeId: string;
  cancelledBy: string;
  reason: string;
}