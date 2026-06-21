import { Login } from './pages/login/login';
import { Register } from './pages/register/register';
import { Dashboard } from './pages/dashboard/dashboard';
import { Routes } from '@angular/router';
import { AccountCreate } from './pages/account-create/account-create';
import { authGuard } from './guards/auth-guard';

export const routes: Routes = [
  { path: '', component: Login },
  { path: 'register', component: Register},
  { path: 'dashboard', component: Dashboard, canActivate: [authGuard] },
  { path:'account-create', component: AccountCreate, canActivate: [authGuard]}
];
