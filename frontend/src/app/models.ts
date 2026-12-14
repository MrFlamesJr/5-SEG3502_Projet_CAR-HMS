export interface Me { userId: string; hikerId: string | null; role: 'HIKER' | 'ADMINISTRATOR'; }

export interface Hike {
  hikeId: string; title: string; description: string; trailName: string | null; difficulty: string;
  startDateTime: string; expectedDuration: string | number; registrationDeadline: string;
  organizerName: string | null; remainingPlaces: number;
}

export interface SignUp { signUpId: string; hikeId: string; hikeTitle: string | null; signedUpAt: string; signUpStatus: string; }

export interface Hiker {
  hikerId: string; email: string; name: string; phoneNumber: string; homeAddress: string; birthDate: string;
  emergencyContactName: string; emergencyContactPhoneNumber: string; skillLevel: string; membershipStatus: string;
  organizerLevel: string | null; certificateNumber: string | null;
  certificationIssueDate: string | null; certificationExpirationDate: string | null;
}

export interface TrailUsageReport {
  trailName: string; startDate: string; endDate: string; hikeCount: number; participantCount: number; cancelledHikeCount: number;
}

export const SKILL_LEVELS = ['BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'EXPERT'];
export const DIFFICULTIES = ['EASY', 'MODERATE', 'DIFFICULT', 'VERY_DIFFICULT'];
export const MEMBERSHIP_STATUSES = ['ACTIVE', 'SUSPENDED', 'EXPIRED'];

export function errorMessage(e: any): string {
  if (e?.status === 0) return 'Le serveur est injoignable.';
  if (e?.status === 401) return 'Identifiants invalides ou session expirée.';
  if (e?.status === 403) return "Vous n'avez pas le droit d'effectuer cette action.";
  return e?.error?.message ?? 'Une erreur est survenue.';
}

// la durée peut arriver en secondes ou en ISO 8601 selon la sérialisation Jackson
export function formatDuration(d: string | number): string {
  let seconds: number;
  if (typeof d === 'number') {
    seconds = d;
  } else {
    const m = /^PT(?:(\d+)H)?(?:(\d+)M)?(?:(\d+(?:\.\d+)?)S)?$/.exec(d);
    seconds = m ? (+(m[1] ?? 0)) * 3600 + (+(m[2] ?? 0)) * 60 + Math.floor(+(m[3] ?? 0)) : 0;
  }
  const h = Math.floor(seconds / 3600);
  const min = Math.floor((seconds % 3600) / 60);
  return `${h} h${min ? ' ' + min + ' min' : ''}`;
}
