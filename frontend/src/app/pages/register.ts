import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Api } from '../api';
import { SKILL_LEVELS, errorMessage } from '../models';

@Component({
  selector: 'app-register',
  imports: [FormsModule],
  template: `
    <h1>Créer un compte randonneur</h1>
    <form class="grid" (ngSubmit)="submit()">
      <label class="wide">Code d'invitation <input name="code" [(ngModel)]="f.invitationCode" required></label>
      <label>Courriel <input name="email" type="email" [(ngModel)]="f.email" required></label>
      <label>Mot de passe <input name="password" type="password" [(ngModel)]="f.password" required autocomplete="new-password"></label>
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
      <label class="wide">Nom du tuteur (si mineur) <input name="guardian" [(ngModel)]="guardianName"></label>
      <label class="wide" style="flex-direction: row; align-items: center; gap: 8px">
        <input name="waiver" type="checkbox" [(ngModel)]="f.liabilityWaiverAccepted"> J'accepte la décharge de responsabilité
      </label>
      <div class="wide actions"><button type="submit" [disabled]="busy()">Créer mon compte</button></div>
    </form>
    @if (error()) { <p class="error">{{ error() }}</p> }
  `,
})
export class RegisterPage {
  private api = inject(Api);
  private router = inject(Router);
  skills = SKILL_LEVELS;
  guardianName = '';
  f = {
    invitationCode: '', email: '', password: '', name: '', phoneNumber: '', homeAddress: '', birthDate: '',
    emergencyContactName: '', emergencyContactPhoneNumber: '', skillLevel: 'BEGINNER', liabilityWaiverAccepted: false,
  };
  busy = signal(false);
  error = signal('');

  submit() {
    this.busy.set(true); this.error.set('');
    this.api.register({ ...this.f, guardianName: this.guardianName.trim() || null }).subscribe({
      next: () => { this.busy.set(false); this.router.navigateByUrl('/login'); },
      error: e => { this.busy.set(false); this.error.set(errorMessage(e)); },
    });
  }
}
