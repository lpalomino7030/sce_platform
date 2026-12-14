import { Injectable, inject } from '@angular/core';
import {HttpClient} from '@angular/common/http';
import { Observable } from 'rxjs';
import {CrearTenantResponse} from '../models/crear-tenant-response';
import {TenantRequest} from '../models/Tenant-Request';
import {TenantResponse} from '../models/tenant-response';
import {TenantUpdateRequest} from '../models/tenant-update-request';

// Centraliza las operaciones HTTP disponibles para administrar tenants.
@Injectable({
  providedIn: 'root',
})
export class TenantService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl =
    'http://localhost:8080';

  // Registra un tenant y su propietario inicial.
  crearTenant(request: TenantRequest) {
    return this.http.post<CrearTenantResponse>(
      `${this.apiUrl}/api/tenants`,
      request
    );
  }

  // Obtiene el listado de tenants visibles.
  listarTenants(): Observable<TenantResponse[]> {
    return this.http.get<TenantResponse[]>(`${this.apiUrl}/api/tenants`);
  }

  // Actualiza los campos editables del tenant indicado.
  actualizarTenant(id: string, request: TenantUpdateRequest): Observable<TenantResponse> {
    return this.http.put<TenantResponse>(`${this.apiUrl}/api/tenants/${id}`, request);
  }

  // Solicita la baja lógica del tenant indicado.
  desactivarTenant(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/api/tenants/${id}`);
  }
}
