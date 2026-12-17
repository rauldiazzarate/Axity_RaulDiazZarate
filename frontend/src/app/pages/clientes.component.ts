import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService, Cliente } from '../api.service';

@Component({
  selector: 'app-clientes',
  standalone: true,
  imports: [ReactiveFormsModule],
  template: `
    <section>
      <h2>Registrar cliente</h2>
      @if (msg) { <div class="msg msg-ok">{{ msg }}</div> }
      @if (err) { <div class="msg msg-err">{{ err }}</div> }
      <form [formGroup]="form" (ngSubmit)="guardar()">
        <input formControlName="nombreCompleto" placeholder="Nombre completo" />
        <input formControlName="direccion" placeholder="Dirección" />
        <input type="date" formControlName="fechaNacimiento" />
        <input formControlName="numeroTelefono" placeholder="Teléfono (10 dígitos)" />
        <button type="submit" [disabled]="form.invalid">Guardar</button>
      </form>
    </section>

    <section>
      <h2>Clientes</h2>
      <table>
        <tr><th>ID</th><th>Nombre</th><th>Dirección</th><th>Nacimiento</th><th>Teléfono</th></tr>
        @for (c of lista; track c.id) {
          <tr>
            <td>{{ c.id }}</td><td>{{ c.nombreCompleto }}</td><td>{{ c.direccion }}</td>
            <td>{{ c.fechaNacimiento }}</td><td>{{ c.numeroTelefono }}</td>
          </tr>
        }
      </table>
    </section>
  `
})
export class ClientesComponent implements OnInit {
  private api = inject(ApiService);
  private fb = inject(FormBuilder);
  lista: Cliente[] = [];
  msg = ''; err = '';
  form = this.fb.group({
    nombreCompleto: ['', Validators.required],
    direccion: ['', Validators.required],
    fechaNacimiento: ['', Validators.required],
    numeroTelefono: ['', [Validators.required, Validators.pattern(/^[0-9]{10,15}$/)]]
  });

  ngOnInit() { this.cargar(); }
  cargar() { this.api.clientes().subscribe(r => this.lista = r); }
  guardar() {
    this.msg = ''; this.err = '';
    this.api.crearCliente(this.form.value as Cliente).subscribe({
      next: () => { this.msg = 'Cliente registrado.'; this.form.reset(); this.cargar(); },
      error: e => this.err = e.error?.mensaje || 'Error al registrar cliente.'
    });
  }
}
