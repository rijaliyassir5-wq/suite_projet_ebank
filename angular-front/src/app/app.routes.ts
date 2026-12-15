import { Routes } from '@angular/router';
import { Accounts } from './accounts/accounts';
import { BotUi } from './bot-ui/bot-ui';
import { Credits } from './credits/credits';
import { Analytics } from './analytics/analytics';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'accounts' },
  { path: 'accounts', component: Accounts },
  { path: 'credits', component: Credits },
  { path: 'analytics', component: Analytics },
  { path: 'bot', component: BotUi },
];
