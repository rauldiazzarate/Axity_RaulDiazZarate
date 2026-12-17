import { Routes } from '@angular/router';
import { authGuard } from './auth';
import { LoginComponent } from './pages/login.component';
import { ClientesComponent } from './pages/clientes.component';
import { VehiculosComponent } from './pages/vehiculos.component';
import { RentasComponent } from './pages/rentas.component';
import { ReportesComponent } from './pages/reportes.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'rentas', component: RentasComponent, canActivate: [authGuard] },
  { path: 'clientes', component: ClientesComponent, canActivate: [authGuard] },
  { path: 'vehiculos', component: VehiculosComponent, canActivate: [authGuard] },
  { path: 'reportes', component: ReportesComponent, canActivate: [authGuard] },
  { path: '', redirectTo: 'rentas', pathMatch: 'full' },
  { path: '**', redirectTo: 'rentas' }
];
