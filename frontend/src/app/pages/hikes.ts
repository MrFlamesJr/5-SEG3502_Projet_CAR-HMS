import { Component, inject, OnInit, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Api } from '../api';
import { DIFFICULTIES, Hike, SignUp, errorMessage, formatDuration } from '../models';

@Component({
  selector: 'app-hikes',
  imports: [FormsModule, DatePipe],
  template: `
    <h1>Randonnées ouvertes</h1>
    <form class="filters" (ngSubmit)="search()">
      <label>Sentier <input name="trail" [(ngModel)]="trailName"></label>
      <label>Date <input name="date" type="date" [(ngModel)]="date"></label>
      <label>Difficulté
        <select name="difficulty" [(ngModel)]="difficulty">
          <option value="">Toutes</option>
          @for (d of difficulties; track d) { <option [value]="d">{{ d }}</option> }
        </select>
      </label>
      <button type="submit">Rechercher</button>
      @if (api.me()?.role === 'HIKER') {
        <button type="button" class="secondary" (click)="forMe()">Pour mon niveau</button>
      }
    </form>

    @if (message()) { <p class="ok">{{ message() }}</p> }
    @if (error()) { <p class="error">{{ error() }}</p> }

    @for (h of hikes(); track h.hikeId) {
      <article class="card">
        <h3>{{ h.title }}</h3>
        <div>{{ h.description }}</div>
        <div class="meta">
          <span>Sentier : {{ h.trailName ?? '—' }}</span>
          <span class="badge">{{ h.difficulty }}</span>
          <span>Départ : {{ h.startDateTime | date: 'yyyy-MM-dd HH:mm' }}</span>
          <span>Durée : {{ duration(h) }}</span>
          <span>Inscription jusqu'au {{ h.registrationDeadline }}</span>
          <span>Organisateur : {{ h.organizerName ?? '—' }}</span>
          <span class="badge" [class.full]="h.remainingPlaces <= 0">
            {{ h.remainingPlaces > 0 ? h.remainingPlaces + ' place(s) restante(s)' : 'Complet (liste d’attente)' }}
          </span>
        </div>
        @if (canCancelHike()) {
          @if (cancelling() === h.hikeId) {
            <form class="filters" (ngSubmit)="cancelHike(h)">
              <label>Raison de l'annulation <input name="reason" [(ngModel)]="reason" required></label>
              <button type="submit" class="danger">Confirmer l'annulation</button>
              <button type="button" class="secondary" (click)="cancelling.set('')">Retour</button>
            </form>
          } @else {
            <div class="actions"><button type="button" class="danger" (click)="cancelling.set(h.hikeId); reason = ''">Annuler la randonnée</button></div>
          }
        }
        @if (api.me()?.role === 'HIKER') {
          <div class="actions">
            @if (status(h.hikeId); as st) {
              <span class="badge">{{ st }}</span>
              <button type="button" class="secondary" (click)="cancelSignUp(h)">Annuler mon inscription</button>
            } @else {
              <button type="button" (click)="signUp(h)">S'inscrire</button>
            }
          </div>
        }
      </article>
    } @empty {
      <p>Aucune randonnée à afficher.</p>
    }
  `,
})
export class HikesPage implements OnInit {
  protected api = inject(Api);
  difficulties = DIFFICULTIES;
  trailName = '';
  date = '';
  difficulty = '';
  hikes = signal<Hike[]>([]);
  mine = signal<SignUp[]>([]);
  message = signal('');
  cancelling = signal('');
  reason = '';
  error = signal('');

  ngOnInit() {
    this.api.loadMe().subscribe(me => {
      if (me?.role === 'HIKER') this.loadMine();
      this.search();
    });
  }

  // l'organisateur ou l'administrateur peut annuler (le backend vérifie qui est l'organisateur)
  canCancelHike() { return this.api.me()?.role === 'ADMINISTRATOR' || this.api.isOrganizer(); }

  cancelHike(h: Hike) {
    this.message.set(''); this.error.set('');
    this.api.cancelHike(h.hikeId, this.reason).subscribe({
      next: () => { this.message.set(`Randonnée « ${h.title} » annulée.`); this.cancelling.set(''); this.search(); },
      error: e => this.error.set(errorMessage(e)),
    });
  }

  duration(h: Hike) { return formatDuration(h.expectedDuration); }

  search() {
    this.error.set('');
    this.api.browseHikes(this.trailName, this.date, this.difficulty).subscribe({
      next: h => this.hikes.set(h),
      error: e => this.error.set(errorMessage(e)),
    });
  }
  forMe() {
    this.error.set('');
    this.api.browseHikesForHiker().subscribe({
      next: h => this.hikes.set(h),
      error: e => this.error.set(errorMessage(e)),
    });
  }
  private loadMine() { this.api.mySignUps().subscribe({ next: s => this.mine.set(s), error: () => undefined }); }

  status(hikeId: string): string | null {
    const s = this.mine().find(x => x.hikeId === hikeId && x.signUpStatus !== 'CANCELLED');
    return s ? s.signUpStatus : null;
  }

  signUp(h: Hike) {
    this.message.set(''); this.error.set('');
    this.api.signUp(h.hikeId).subscribe({
      next: () => { this.message.set(`Inscription enregistrée pour « ${h.title} ».`); this.loadMine(); this.search(); },
      error: e => this.error.set(errorMessage(e)),
    });
  }
  cancelSignUp(h: Hike) {
    this.message.set(''); this.error.set('');
    this.api.cancelSignUp(h.hikeId).subscribe({
      next: () => { this.message.set(`Inscription annulée pour « ${h.title} ».`); this.loadMine(); this.search(); },
      error: e => this.error.set(errorMessage(e)),
    });
  }
}
