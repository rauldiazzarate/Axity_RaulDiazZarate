import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ApiService, Cliente, RentaRes, Vehiculo } from '../api.service';

@Component({
  selector: 'app-rentas',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <section>
      <h2>Nueva renta</h2>
      @if (msg) { <div class="msg msg-ok">{{ msg }}</div> }
      @if (err) { <div class="msg msg-err">{{ err }}</div> }
      <form [formGroup]="form" (ngSubmit)="rentar()">
        <select formControlName="clienteId">
          <option value="">Cliente</option>
          @for (c of clientes; track c.id) {
            <option [value]="c.id">{{ c.nombreCompleto }}</option>
          }
        </select>
        <select formControlName="vehiculoId">
          <option value="">Vehículo disponible</option>
          @for (v of disponibles; track v.id) {
            <option [value]="v.id">{{ v.placa }} - {{ v.marca }} {{ v.modelo }} [{{ v.estado }}] {{ v.tarifaDiaria | currency }}/día</option>
          }
        </select>
        <input type="date" formControlName="fechaInicio" />
        <input type="date" formControlName="fechaFinEstimada" />
        <button type="submit" [disabled]="form.invalid">Rentar</button>
      </form>
    </section>

    <section>
      <h2>Rentas activas y devoluciones</h2>
      <table>
        <tr><th>ID</th><th>Cliente</th><th>Vehículo</th><th>Inicio</th><th>Fin est.</th><th>Total est.</th><th>Devolver</th></tr>
        @for (r of activas; track r.id) {
          <tr>
            <td>{{ r.id }}</td><td>{{ r.clienteNombre }}</td>
            <td>{{ r.vehiculoPlaca }} ({{ r.vehiculoDescripcion }})</td>
            <td>{{ r.fechaInicio }}</td><td>{{ r.fechaFinEstimada }}</td>
            <td>{{ r.montoTotal | currency }}</td>
            <td>
              <button class="ok" (click)="devolver(r.id, false)">OK</button>
              <button class="err" (click)="devolver(r.id, true)">Con falla</button>
            </td>
          </tr>
        }
      </table>
    </section>
  `
})
export class RentasComponent implements OnInit {
  private api = inject(ApiService);
  private fb = inject(FormBuilder);
  clientes: Cliente[] = [];
  disponibles: Vehiculo[] = [];
  activas: RentaRes[] = [];
  msg = ''; err = '';
  form = this.fb.group({
    clienteId: ['', Validators.required],
    vehiculoId: ['', Validators.required],
    fechaInicio: [this.fecha(0), Validators.required],
    fechaFinEstimada: [this.fecha(1), Validators.required]
  });

  ngOnInit() { this.cargar(); }
  cargar() {
    this.api.clientes().subscribe(r => this.clientes = r);
    this.api.disponibles().subscribe(r => this.disponibles = r);
    this.api.activas().subscribe(r => this.activas = r);
  }
  rentar() {
    this.msg = ''; this.err = '';
    const v = this.form.value;
    this.api.crearRenta({
      clienteId: Number(v.clienteId), vehiculoId: Number(v.vehiculoId),
      fechaInicio: v.fechaInicio!, fechaFinEstimada: v.fechaFinEstimada!
    }).subscribe({
      next: () => { this.msg = 'Renta registrada.'; this.form.patchValue({ clienteId: '', vehiculoId: '' }); this.cargar(); },
      error: e => this.err = e.error?.mensaje || 'Error al registrar renta.'
    });
  }
  devolver(id: number, falla: boolean) {
    this.msg = ''; this.err = '';
    this.api.devolver(id, {
      fechaDevolucionReal: this.fecha(0),
      tieneFallaMecanica: falla,
      observacionesDevolucion: falla ? 'Reporta falla mecánica' : 'Devuelto en buen estado'
    }).subscribe({
      next: () => {
        this.msg = falla ? 'Devolución registrada (FALLA_MECANICA).' : 'Devolución registrada (DISPONIBLE).';
        this.cargar();
      },
      error: e => this.err = e.error?.mensaje || 'Error al registrar devolución.'
    });
  }
  private fecha(dias: number): string {
    const d = new Date(); d.setDate(d.getDate() + dias);
    return d.toISOString().split('T')[0];
  }
}
