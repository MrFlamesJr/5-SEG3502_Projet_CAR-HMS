import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from '../api';
import { Hiker, SKILL_LEVELS, errorMessage } from '../models';

@Component({
  selector: 'app-profile',
  imports: [FormsModule],
  template: `
    <h1>Mon profil</h1>
    @if (hiker(); as h) {
      <p class="meta">
        <span>Courriel : {{ h.email }}</span>
        <span class="badge">Adhésion : {{ h.membershipStatus }}</span>
        @if (h.organizerLevel) { <span class="badge">Organisateur : {{ h.organizerLevel }}</span> }
      </p>
      <form class="grid" (ngSubmit)="save()">
        <label>Nom complet <input name="name" [(ngModel)]="f.name" required></label>
        <label>Téléphone <input name="phone" [(ngModel)]="f.phoneNumber" required></label>
        <label class="wide">Adresse <input name="address" [(ngModel)]="f.homeAddress" required></label>
        <label>Date de naissance <input name="birth" type="date" [(ngModel)]="f.birthDate" required></label>
        <label>Niveau
          <select name="skill" [(ngModel)]="f.skillLevel">
            @for (s of skills; track s) { <option [value]="s">{{ s }}</option> }
          </select>
        </label>
        <label>Contact d'urgence (nom) <input name="ecName" [(ngModel)]="f.emergencyContactName" required></label>
        <label>Contact d'urgence (téléphone) <input name="ecPhone" [(ngModel)]="f.emergencyContactPhoneNumber" required></label>
        <div class="wide actions"><button type="submit">Enregistrer</button></div>
      </form>
    }
    @if (message()) { <p class="ok">{{ message() }}</p> }
    @if (error()) { <p class="error">{{ error() }}</p> }
  `,
})
export class ProfilePage implements OnInit {
  private api = inject(Api);
  skills = SKILL_LEVELS;
  hiker = signal<Hiker | null>(null);
  message = signal('');
  error = signal('');
  f = { name: '', phoneNumber: '', homeAddress: '', birthDate: '', emergencyContactName: '', emergencyContactPhoneNumber: '', skillLevel: 'BEGINNER' };

  ngOnInit() {
    this.api.myProfile().subscribe({
      next: h => {
        this.hiker.set(h);
        this.f = {
          name: h.name, phoneNumber: h.phoneNumber, homeAddress: h.homeAddress, birthDate: h.birthDate,
          emergencyContactName: h.emergencyContactName, emergencyContactPhoneNumber: h.emergencyContactPhoneNumber,
          skillLevel: h.skillLevel,
        };
      },
      error: e => this.error.set(errorMessage(e)),
    });
  }

  save() {
    this.message.set(''); this.error.set('');
    this.api.updateProfile({ hikerId: '', ...this.f }).subscribe({
      next: () => this.message.set('Profil mis à jour.'),
      error: e => this.error.set(errorMessage(e)),
    });
  }
}
