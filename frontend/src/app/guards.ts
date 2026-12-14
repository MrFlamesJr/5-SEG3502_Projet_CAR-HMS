import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { map } from 'rxjs';
import { Api } from './api';

function roleGuard(role: 'HIKER' | 'ADMINISTRATOR' | null): CanActivateFn {
  return () => {
    const api = inject(Api);
    const router = inject(Router);
    return api.loadMe().pipe(map(me => {
      if (!me) return router.parseUrl('/login');
      if (role && me.role !== role) return router.parseUrl('/hikes');
      return true;
    }));
  };
}

export const loggedIn = roleGuard(null);
export const hikerOnly = roleGuard('HIKER');
export const adminOnly = roleGuard('ADMINISTRATOR');
