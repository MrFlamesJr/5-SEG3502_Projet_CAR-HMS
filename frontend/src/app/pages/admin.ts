import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from '../api';
import { DIFFICULTIES, Hiker, MEMBERSHIP_STATUSES, TrailUsageReport, errorMessage } from '../models';

@Component({
  selector: 'app-admin',
  imports: [FormsModule],
  template: `
    <h1>Administration</h1>
    @if (message()) { <p class="ok">{{ message() }}</p> }
    @if (error()) { <p class="error">{{ error() }}</p> }

    <h2>Membres</h2>
    <table>
      <thead><tr><th>Nom</th><th>Courriel</th><th>Niveau</th><th>Adhésion</th><th>Organisateur</th><th></th></tr></thead>
      <tbody>
        @for (h of hikers(); track h.hikerId) {
          <tr>
            <td>{{ h.name }}</td>
            <td>{{ h.email }}</td>
            <td>{{ h.skillLevel }}</td>
            <td>
              <select [ngModel]="h.membershipStatus" (ngModelChange)="setMembership(h, $event)" [name]="'m' + h.hikerId">
                @for (s of statuses; track s) { <option [value]="s">{{ s }}</option> }
              </select>
            </td>
            <td>{{ h.organizerLevel ?? '—' }}</td>
            <td><button type="button" class="secondary" (click)="pick(h)">Certification</button></td>
          </tr>
        }
      </tbody>
    </table>

    @if (cert.hikerId) {
      <h2>Enregistrer une certification d'organisateur</h2>
      <form class="grid" (ngSubmit)="saveCertification()">
        <label>Numéro de certificat <input name="num" [(ngModel)]="cert.certificateNumber" required></label>
        <label>Niveau d'organisateur
          <select name="level" [(ngModel)]="cert.organizerLevel">
            @for (d of difficulties; track d) { <option [value]="d">{{ d }}</option> }
          </select>
        </label>
        <label>Date d'émission <input name="issue" type="date" [(ngModel)]="cert.issueDate" required></label>
        <label>Date d'expiration <input name="exp" type="date" [(ngModel)]="cert.expirationDate" required></label>
        <div class="wide actions">
          <button type="submit">Enregistrer</button>
          <button type="button" class="secondary" (click)="cert.hikerId = ''">Fermer</button>
        </div>
      </form>
    }

    <h2>Rapport d'utilisation d'un sentier</h2>
    <form class="grid" (ngSubmit)="report()">
      <label>Sentier <input name="trail" [(ngModel)]="r.trailName" required></label>
      <label>Du <input name="from" type="date" [(ngModel)]="r.startDate" required></label>
      <label>Au <input name="to" type="date" [(ngModel)]="r.endDate" required></label>
      <div class="wide actions"><button type="submit">Générer le rapport</button></div>
    </form>
    @if (result(); as x) {
      <table>
        <tbody>
          <tr><th>Sentier</th><td>{{ x.trailName }}</td></tr>
          <tr><th>Période</th><td>{{ x.startDate }} au {{ x.endDate }}</td></tr>
          <tr><th>Randonnées</th><td>{{ x.hikeCount }}</td></tr>
          <tr><th>Participants</th><td>{{ x.participantCount }}</td></tr>
          <tr><th>Randonnées annulées</th><td>{{ x.cancelledHikeCount }}</td></tr>
        </tbody>
      </table>
    }
  `,
})
export class AdminPage implements OnInit {
  private api = inject(Api);
  statuses = MEMBERSHIP_STATUSES;
  difficulties = DIFFICULTIES;
  hikers = signal<Hiker[]>([]);
  result = signal<TrailUsageReport | null>(null);
  message = signal('');
  error = signal('');
  cert = { hikerId: '', certificateNumber: '', issueDate: '', expirationDate: '', organizerLevel: 'EASY' };
  r = { trailName: '', startDate: '', endDate: '' };

  ngOnInit() {
    this.loadHikers();
  }
  private loadHikers() { this.api.hikers().subscribe({ next: h => this.hikers.set(h), error: e => this.error.set(errorMessage(e)) }); }
  private reset() { this.message.set(''); this.error.set(''); }

  setMembership(h: Hiker, status: string) {
    this.reset();
    this.api.updateMembership(h.hikerId, status).subscribe({
      next: () => { this.message.set(`Adhésion de ${h.name} : ${status}.`); this.loadHikers(); },
      error: e => { this.error.set(errorMessage(e)); this.loadHikers(); },
    });
  }
  pick(h: Hiker) { this.cert = { ...this.cert, hikerId: h.hikerId }; }
  saveCertification() {
    this.reset();
    this.api.recordCertification(this.cert).subscribe({
      next: () => { this.message.set('Certification enregistrée.'); this.cert.hikerId = ''; this.loadHikers(); },
      error: e => this.error.set(errorMessage(e)),
    });
  }
  report() {
    this.reset();
    this.api.trailUsageReport(this.r.trailName, this.r.startDate, this.r.endDate).subscribe({
      next: x => this.result.set(x),
      error: e => this.error.set(errorMessage(e)),
    });
  }
}
