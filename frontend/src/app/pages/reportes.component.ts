import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ApiService, RentaRes, ReporteDisp } from '../api.service';

@Component({
  selector: 'app-reportes',
  standalone: true,
  imports: [CommonModule],
  template: `
    @if (disp) {
      <section>
        <h2>Disponibilidad de vehículos</h2>
        <p>
          Total: <strong>{{ disp.totalFlotilla }}</strong> |
          Disponibles: <strong>{{ disp.disponibles }}</strong> |
          Rentados: <strong>{{ disp.rentados }}</strong> |
          Con falla: <strong>{{ disp.conFallaMecanica }}</strong>
        </p>
        <table>
          <tr><th>Placa</th><th>Vehículo</th><th>Categoría</th><th>Tarifa</th></tr>
          @for (v of disp.vehiculosDisponibles; track v.id) {
            <tr><td>{{ v.placa }}</td><td>{{ v.marca }} {{ v.modelo }}</td><td>{{ v.categoriaNombre }}</td><td>{{ v.tarifaDiaria | currency }}</td></tr>
          }
        </table>
      </section>
    }

    <section>
      <h2>Rentas activas ({{ activas.length }})</h2>
      <table>
        <tr><th>ID</th><th>Cliente</th><th>Vehículo</th><th>Inicio</th><th>Fin est.</th><th>Monto est.</th></tr>
        @for (r of activas; track r.id) {
          <tr>
            <td>{{ r.id }}</td><td>{{ r.clienteNombre }}</td><td>{{ r.vehiculoPlaca }}</td>
            <td>{{ r.fechaInicio }}</td><td>{{ r.fechaFinEstimada }}</td><td>{{ r.montoTotal | currency }}</td>
          </tr>
        }
      </table>
    </section>

    <section>
      <h2>Rentas realizadas ({{ realizadas.length }})</h2>
      <table>
        <tr><th>ID</th><th>Cliente</th><th>Vehículo</th><th>Inicio</th><th>Devolución</th><th>Estado</th><th>Total</th></tr>
        @for (r of realizadas; track r.id) {
          <tr>
            <td>{{ r.id }}</td><td>{{ r.clienteNombre }}</td><td>{{ r.vehiculoPlaca }}</td>
            <td>{{ r.fechaInicio }}</td><td>{{ r.fechaDevolucionReal || 'En curso' }}</td>
            <td>{{ r.estadoRenta }}</td><td>{{ r.montoTotal | currency }}</td>
          </tr>
        }
      </table>
    </section>
  `
})
export class ReportesComponent implements OnInit {
  private api = inject(ApiService);
  disp: ReporteDisp | null = null;
  activas: RentaRes[] = [];
  realizadas: RentaRes[] = [];

  ngOnInit() {
    this.api.reporteDisp().subscribe(r => this.disp = r);
    this.api.activas().subscribe(r => this.activas = r);
    this.api.realizadas().subscribe(r => this.realizadas = r);
  }
}
