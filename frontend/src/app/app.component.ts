import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './auth';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    @if (auth.autenticado()) {
      <nav>
        <strong>Renta de Vehículos</strong>
        <a routerLink="/rentas" routerLinkActive="active">Rentas</a>
        <a routerLink="/clientes" routerLinkActive="active">Clientes</a>
        <a routerLink="/vehiculos" routerLinkActive="active">Vehículos</a>
        <a routerLink="/reportes" routerLinkActive="active">Reportes</a>
        <span class="right">
          {{ auth.usuario() }}
          <button class="sec" (click)="salir()">Salir</button>
        </span>
      </nav>
      <main><router-outlet /></main>
    } @else {
      <router-outlet />
    }
  `
})
export class AppComponent {
  auth = inject(AuthService);
  private router = inject(Router);
  salir() { this.auth.logout(); this.router.navigate(['/login']); }
}
