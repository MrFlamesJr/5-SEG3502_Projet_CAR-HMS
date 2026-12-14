import { Component, inject, OnInit, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Api } from '../api';
import { SignUp, errorMessage } from '../models';

@Component({
  selector: 'app-my-signups',
  imports: [DatePipe],
  template: `
    <h1>Mes inscriptions</h1>
    @if (message()) { <p class="ok">{{ message() }}</p> }
    @if (error()) { <p class="error">{{ error() }}</p> }
    <table>
      <thead><tr><th>Randonnée</th><th>Inscrit le</th><th>Statut</th><th></th></tr></thead>
      <tbody>
        @for (s of signUps(); track s.signUpId) {
          <tr>
            <td>{{ s.hikeTitle ?? s.hikeId }}</td>
            <td>{{ s.signedUpAt | date: 'yyyy-MM-dd HH:mm' }}</td>
            <td><span class="badge">{{ s.signUpStatus }}</span></td>
            <td>@if (s.signUpStatus !== 'CANCELLED') { <button type="button" class="secondary" (click)="cancel(s)">Annuler</button> }</td>
          </tr>
        } @empty {
          <tr><td colspan="4">Aucune inscription.</td></tr>
        }
      </tbody>
    </table>
  `,
})
export class MySignUpsPage implements OnInit {
  private api = inject(Api);
  signUps = signal<SignUp[]>([]);
  message = signal('');
  error = signal('');

  ngOnInit() { this.load(); }
  load() { this.api.mySignUps().subscribe({ next: s => this.signUps.set(s), error: e => this.error.set(errorMessage(e)) }); }
  cancel(s: SignUp) {
    this.message.set(''); this.error.set('');
    this.api.cancelSignUp(s.hikeId).subscribe({
      next: () => { this.message.set('Inscription annulée.'); this.load(); },
      error: e => this.error.set(errorMessage(e)),
    });
  }
}
