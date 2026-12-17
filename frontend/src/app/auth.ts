import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpInterceptorFn } from '@angular/common/http';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, tap, throwError } from 'rxjs';

export interface LoginRes {
  token: string;
  numeroEmpleado: string;
  nombreCompleto: string;
  rol: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private readonly url = 'http://localhost:8080/api/auth/login';

  login(numeroEmpleado: string, password: string) {
    return this.http.post<LoginRes>(this.url, { numeroEmpleado, password }).pipe(
      tap(res => {
        localStorage.setItem('jwt', res.token);
        localStorage.setItem('usuario', res.nombreCompleto);
      })
    );
  }

  token(): string | null { return localStorage.getItem('jwt'); }
  usuario(): string { return localStorage.getItem('usuario') || ''; }
  autenticado(): boolean { return !!this.token(); }
  logout() { localStorage.removeItem('jwt'); localStorage.removeItem('usuario'); }
}

export const authGuard: CanActivateFn = () =>
  inject(AuthService).autenticado() ? true : inject(Router).createUrlTree(['/login']);

export const jwtInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const t = auth.token();
  if (t) {
    req = req.clone({ setHeaders: { Authorization: `Bearer ${t}` } });
  }
  return next(req).pipe(
    catchError(err => {
      if (err.status === 401 && !req.url.includes('/auth/login')) {
        auth.logout();
        router.navigate(['/login']);
      }
      return throwError(() => err);
    })
  );
};
