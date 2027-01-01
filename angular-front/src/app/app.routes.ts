import { inject } from '@angular/core';
import { CanActivateFn, Router, Routes } from '@angular/router';
import { Accounts } from './accounts/accounts';
import { BotUi } from './bot-ui/bot-ui';
import { Credits } from './credits/credits';
import { Analytics } from './analytics/analytics';
import { Auth } from './services/auth';

/** In secured mode these pages are for advisers: the gateway refuses their data to clients. */
const conseillerOnly: CanActivateFn = () => {
  const auth = inject(Auth);
  return !auth.secured || auth.isConseiller() || inject(Router).parseUrl('/accounts');
};

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'accounts' },
  { path: 'accounts', component: Accounts },
  { path: 'credits', component: Credits },
  { path: 'analytics', component: Analytics, canActivate: [conseillerOnly] },
  { path: 'bot', component: BotUi, canActivate: [conseillerOnly] },
];
