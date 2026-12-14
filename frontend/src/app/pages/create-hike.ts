import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Api } from '../api';
import { errorMessage } from '../models';

@Component({
  selector: 'app-create-hike',
  imports: [FormsModule],
  template: `
    <h1>Créer une randonnée</h1>
    <form class="grid" (ngSubmit)="submit()">
      <label class="wide">Titre <input name="title" [(ngModel)]="title" required></label>
      <label class="wide">Description <textarea name="description" rows="3" [(ngModel)]="description" required></textarea></label>
      <label>Sentier <input name="trail" [(ngModel)]="trailName" required></label>
      <label>Date et heure de départ <input name="start" type="datetime-local" [(ngModel)]="start" required></label>
      <label>Durée prévue (heures) <input name="hours" type="number" min="0" [(ngModel)]="hours" required></label>
      <label>Durée prévue (minutes) <input name="minutes" type="number" min="0" max="59" [(ngModel)]="minutes"></label>
      <label>Date limite d'inscription <input name="deadline" type="date" [(ngModel)]="deadline" required></label>
      <label>Capacité <input name="capacity" type="number" min="1" [(ngModel)]="capacity" required></label>
      <div class="wide actions"><button type="submit" [disabled]="busy()">Créer la randonnée</button></div>
    </form>
    @if (error()) { <p class="error">{{ error() }}</p> }
  `,
})
export class CreateHikePage {
  private api = inject(Api);
  private router = inject(Router);
  title = ''; description = ''; trailName = ''; start = ''; deadline = '';
  hours = 2; minutes = 0; capacity = 10;
  busy = signal(false);
  error = signal('');

  submit() {
    this.busy.set(true); this.error.set('');
    const dto = {
      organizerId: '', // remplacé côté serveur par l'utilisateur connecté
      title: this.title,
      description: this.description,
      trailName: this.trailName,
      startDateTime: this.start.length === 16 ? this.start + ':00' : this.start,
      expectedDuration: `PT${this.hours || 0}H${this.minutes || 0}M`,
      registrationDeadline: this.deadline,
      capacity: this.capacity,
    };
    this.api.createHike(dto).subscribe({
      next: () => { this.busy.set(false); this.router.navigateByUrl('/hikes'); },
      error: e => { this.busy.set(false); this.error.set(errorMessage(e)); },
    });
  }
}
