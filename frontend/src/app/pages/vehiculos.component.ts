import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ApiService, Categoria, Vehiculo } from '../api.service';

@Component({
  selector: 'app-vehiculos',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <section>
      <h2>Registrar vehículo</h2>
      @if (msg) { <div class="msg msg-ok">{{ msg }}</div> }
      @if (err) { <div class="msg msg-err">{{ err }}</div> }
      <form [formGroup]="form" (ngSubmit)="guardar()">
        <input formControlName="placa" placeholder="Placa" />
        <input formControlName="marca" placeholder="Marca" />
        <input formControlName="modelo" placeholder="Modelo" />
        <input type="number" formControlName="anio" placeholder="Año" style="width:90px" />
        <input formControlName="color" placeholder="Color" />
        <input type="number" formControlName="tarifaDiaria" placeholder="Tarifa/día" style="width:110px" />
        <select formControlName="categoriaId">
          <option value="">Categoría</option>
          @for (cat of categorias; track cat.id) {
            <option [value]="cat.id">{{ cat.nombre }}</option>
          }
        </select>
        <button type="submit" [disabled]="form.invalid">Guardar</button>
      </form>
    </section>

    <section>
      <h2>Flotilla</h2>
      <table>
        <tr><th>Placa</th><th>Vehículo</th><th>Año</th><th>Categoría</th><th>Tarifa</th><th>Estado</th><th>Acción</th></tr>
        @for (v of lista; track v.id) {
          <tr>
            <td>{{ v.placa }}</td><td>{{ v.marca }} {{ v.modelo }}</td><td>{{ v.anio }}</td>
            <td>{{ v.categoriaNombre }}</td><td>{{ v.tarifaDiaria | currency }}</td><td>{{ v.estado }}</td>
            <td>
              @if (v.estado === 'DISPONIBLE') {
                <button class="err" (click)="estado(v.id!, 'FALLA_MECANICA')">Marcar falla</button>
              } @else if (v.estado === 'FALLA_MECANICA') {
                <button class="ok" (click)="estado(v.id!, 'DISPONIBLE')">Habilitar</button>
              }
            </td>
          </tr>
        }
      </table>
    </section>
  `
})
export class VehiculosComponent implements OnInit {
  private api = inject(ApiService);
  private fb = inject(FormBuilder);
  lista: Vehiculo[] = [];
  categorias: Categoria[] = [];
  msg = ''; err = '';
  form = this.fb.group({
    placa: ['', Validators.required], marca: ['', Validators.required], modelo: ['', Validators.required],
    anio: [2024, Validators.required], color: ['', Validators.required],
    tarifaDiaria: [600, Validators.required], categoriaId: ['', Validators.required]
  });

  ngOnInit() {
    this.api.categorias().subscribe(r => this.categorias = r);
    this.cargar();
  }
  cargar() { this.api.vehiculos().subscribe(r => this.lista = r); }
  guardar() {
    this.msg = ''; this.err = '';
    const v = this.form.value;
    this.api.crearVehiculo({
      placa: v.placa!, marca: v.marca!, modelo: v.modelo!, anio: Number(v.anio),
      color: v.color!, tarifaDiaria: Number(v.tarifaDiaria), categoriaId: Number(v.categoriaId)
    }).subscribe({
      next: () => { this.msg = 'Vehículo agregado.'; this.form.reset({ anio: 2024, tarifaDiaria: 600, categoriaId: '' }); this.cargar(); },
      error: e => this.err = e.error?.mensaje || 'Error al registrar vehículo.'
    });
  }
  estado(id: number, st: string) {
    this.msg = ''; this.err = '';
    this.api.cambiarEstado(id, st).subscribe({
      next: () => { this.msg = `Estado actualizado a ${st}.`; this.cargar(); },
      error: e => this.err = e.error?.mensaje || 'Error al cambiar estado.'
    });
  }
}
