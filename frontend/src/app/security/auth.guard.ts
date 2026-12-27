import { inject } from '@angular/core';
import { CanActivateChildFn, Router } from '@angular/router';

import { AuthService } from '../services/auth.service';

// Called before each page of a space. The expected role is written in app.routes.ts.
// It only hides pages: the real protection is in the API.
export const authGuard: CanActivateChildFn = (route) => {
  const router = inject(Router);
  const session = inject(AuthService).session();

  if (!session) {
    return router.createUrlTree(['/login']);
  }
  if (session.role !== route.data['role']) {
    return router.createUrlTree(['/interdit']);
  }
  return true;
};
