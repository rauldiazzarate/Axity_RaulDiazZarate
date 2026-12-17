import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../auth';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule],
  template: `
    <div class="login-box">
      <h2>Iniciar sesión</h2>
      <p>Rol: EMPLOYEE</p>
      @if (error) { <div class="msg msg-err">{{ error }}</div> }
      <form [formGroup]="form" (ngSubmit)="entrar()">
        <input formControlName="numeroEmpleado" placeholder="Número de empleado" />
        <input type="password" formControlName="password" placeholder="Contraseña" />
        <button type="submit" [disabled]="form.invalid">Entrar</button>
      </form>
      <small>Prueba: EMP-001 / Admin123*</small>
    </div>
  `
})
export class LoginComponent {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);
  private router = inject(Router);
  error = '';
  form = this.fb.group({
    numeroEmpleado: ['EMP-001', Validators.required],
    password: ['Admin123*', Validators.required]
  });

  entrar() {
    this.error = '';
    const v = this.form.value;
    this.auth.login(v.numeroEmpleado!, v.password!).subscribe({
      next: () => this.router.navigate(['/rentas']),
      error: () => this.error = 'Credenciales inválidas o backend apagado.'
    });
  }
}
