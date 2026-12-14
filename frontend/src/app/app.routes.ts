import { Routes } from '@angular/router';
import { adminOnly, hikerOnly, loggedIn } from './guards';
import { HikesPage } from './pages/hikes';
import { LoginPage } from './pages/login';
import { RegisterPage } from './pages/register';
import { CreateHikePage } from './pages/create-hike';
import { MySignUpsPage } from './pages/my-signups';
import { ProfilePage } from './pages/profile';
import { AdminPage } from './pages/admin';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'hikes' },
  { path: 'hikes', component: HikesPage },
  { path: 'login', component: LoginPage },
  { path: 'register', component: RegisterPage },
  { path: 'create-hike', component: CreateHikePage, canActivate: [hikerOnly] },
  { path: 'my-signups', component: MySignUpsPage, canActivate: [hikerOnly] },
  { path: 'profile', component: ProfilePage, canActivate: [hikerOnly] },
  { path: 'admin', component: AdminPage, canActivate: [adminOnly] },
  { path: '**', redirectTo: 'hikes' },
];
