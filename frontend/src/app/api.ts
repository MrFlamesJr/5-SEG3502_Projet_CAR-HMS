import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable, tap, of, catchError } from 'rxjs';
import { Hike, Hiker, Me, SignUp, TrailUsageReport } from './models';

@Injectable({ providedIn: 'root' })
export class Api {
  private http = inject(HttpClient);
  readonly me = signal<Me | null>(null);
  // organisateur = organizerLevel non nul dans /api/hikers/me (le backend vérifie quand même)
  readonly isOrganizer = signal(false);

  // --- authentification (session avec cookie, le backend répond 200 ou 401) ---
  login(email: string, password: string): Observable<unknown> {
    const body = new HttpParams().set('username', email).set('password', password);
    return this.http.post('/api/login', body.toString(), {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
    });
  }
  loadMe(): Observable<Me | null> {
    return this.http.get<Me>('/api/me').pipe(
      tap(m => {
        this.me.set(m);
        if (m?.role === 'HIKER') {
          this.myProfile().subscribe({ next: h => this.isOrganizer.set(!!h.organizerLevel), error: () => this.isOrganizer.set(false) });
        } else {
          this.isOrganizer.set(false);
        }
      }),
      catchError(() => { this.me.set(null); this.isOrganizer.set(false); return of(null); })
    );
  }
  logout(): Observable<unknown> {
    return this.http.post('/api/logout', {}).pipe(tap(() => { this.me.set(null); this.isOrganizer.set(false); }));
  }

  // --- randonnées ---
  browseHikes(trailName?: string, date?: string, difficulty?: string): Observable<Hike[]> {
    let p = new HttpParams();
    if (trailName) p = p.set('trailName', trailName);
    if (date) p = p.set('date', date);
    if (difficulty) p = p.set('difficulty', difficulty);
    return this.http.get<Hike[]>('/api/hikes', { params: p });
  }
  browseHikesForHiker(): Observable<Hike[]> { return this.http.get<Hike[]>('/api/hikes/for-hiker'); }
  createHike(dto: object): Observable<{ id: string }> { return this.http.post<{ id: string }>('/api/hikes', dto); }
  cancelHike(hikeId: string, reason: string) { return this.http.post('/api/hikes/cancel', { userId: '', hikeId, reason }); }

  // --- inscriptions ---
  signUp(hikeId: string) { return this.http.post('/api/signups', { hikerId: '', hikeId }); }
  cancelSignUp(hikeId: string) { return this.http.post('/api/signups/cancel', { hikerId: '', hikeId }); }
  mySignUps(): Observable<SignUp[]> { return this.http.get<SignUp[]>('/api/signups'); }

  // --- randonneurs ---
  register(dto: object): Observable<{ id: string }> { return this.http.post<{ id: string }>('/api/hikers', dto); }
  myProfile(): Observable<Hiker> { return this.http.get<Hiker>('/api/hikers/me'); }
  updateProfile(dto: object) { return this.http.put('/api/hikers/me', dto); }
  hikers(): Observable<Hiker[]> { return this.http.get<Hiker[]>('/api/hikers'); }
  updateMembership(hikerId: string, membershipStatus: string) {
    return this.http.put('/api/hikers/membership', { hikerId, membershipStatus });
  }
  recordCertification(dto: object) { return this.http.put('/api/hikers/certification', dto); }

  // --- administration ---
  trailUsageReport(trailName: string, startDate: string, endDate: string): Observable<TrailUsageReport> {
    const p = new HttpParams().set('trailName', trailName).set('startDate', startDate).set('endDate', endDate);
    return this.http.get<TrailUsageReport>('/api/reports/trail-usage', { params: p });
  }
}
