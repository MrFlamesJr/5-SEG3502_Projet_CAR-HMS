import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Api } from '../api';
import { errorMessage } from '../models';

@Component({
  selector: 'app-login',
  imports: [FormsModule, RouterLink],
  template: `
    <h1>Connexion</h1>
    <form class="grid" (ngSubmit)="submit()">
      <label class="wide">Courriel <input name="email" type="email" [(ngModel)]="email" required autocomplete="username"></label>
      <label class="wide">Mot de passe <input name="password" type="password" [(ngModel)]="password" required autocomplete="current-password"></label>
      <div class="wide actions">
        <button type="submit" [disabled]="busy()">Se connecter</button>
        <a routerLink="/register">Pas de compte ? Créer un compte</a>
      </div>
    </form>
    @if (error()) { <p class="error">{{ error() }}</p> }
  `,
})
export class LoginPage {
  private api = inject(Api);
  private router = inject(Router);
  email = '';
  password = '';
  busy = signal(false);
  error = signal('');

  submit() {
    this.busy.set(true);
    this.error.set('');
    this.api.login(this.email, this.password).subscribe({
      next: () => this.api.loadMe().subscribe(me => {
        this.busy.set(false);
        this.router.navigateByUrl(me?.role === 'ADMINISTRATOR' ? '/admin' : '/hikes');
      }),
      error: e => { this.busy.set(false); this.error.set(errorMessage(e)); },
    });
  }
}
