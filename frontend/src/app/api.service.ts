import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface Cliente {
  id?: number; nombreCompleto: string; direccion: string; fechaNacimiento: string; numeroTelefono: string;
}
export interface Categoria { id: number; nombre: string; tarifaBaseDiaria: number; }
export interface Vehiculo {
  id?: number; placa: string; marca: string; modelo: string; anio: number; color: string;
  tarifaDiaria: number; estado?: string; categoriaId: number; categoriaNombre?: string;
}
export interface RentaRes {
  id: number; clienteNombre: string; vehiculoPlaca: string; vehiculoDescripcion: string;
  empleadoNumero: string; fechaInicio: string; fechaFinEstimada: string;
  fechaDevolucionReal?: string; montoTotal: number; estadoRenta: string;
}
export interface ReporteDisp {
  totalFlotilla: number; disponibles: number; rentados: number; conFallaMecanica: number;
  vehiculosDisponibles: Vehiculo[];
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);
  private readonly base = 'http://localhost:8080/api';

  clientes() { return this.http.get<Cliente[]>(`${this.base}/clientes`); }
  crearCliente(c: Cliente) { return this.http.post<Cliente>(`${this.base}/clientes`, c); }

  vehiculos() { return this.http.get<Vehiculo[]>(`${this.base}/vehiculos`); }
  disponibles() { return this.http.get<Vehiculo[]>(`${this.base}/vehiculos/disponibles`); }
  categorias() { return this.http.get<Categoria[]>(`${this.base}/vehiculos/categorias`); }
  crearVehiculo(v: Vehiculo) { return this.http.post<Vehiculo>(`${this.base}/vehiculos`, v); }
  cambiarEstado(id: number, estado: string) {
    return this.http.patch<Vehiculo>(`${this.base}/vehiculos/${id}/estado?estado=${estado}`, {});
  }

  crearRenta(data: { clienteId: number; vehiculoId: number; fechaInicio: string; fechaFinEstimada: string }) {
    return this.http.post<RentaRes>(`${this.base}/rentas`, data);
  }
  devolver(id: number, data: { fechaDevolucionReal: string; tieneFallaMecanica: boolean; observacionesDevolucion: string }) {
    return this.http.post<RentaRes>(`${this.base}/rentas/${id}/devolucion`, data);
  }

  activas() { return this.http.get<RentaRes[]>(`${this.base}/reportes/rentas-activas`); }
  realizadas() { return this.http.get<RentaRes[]>(`${this.base}/reportes/rentas-realizadas`); }
  reporteDisp() { return this.http.get<ReporteDisp>(`${this.base}/reportes/disponibilidad`); }
}
