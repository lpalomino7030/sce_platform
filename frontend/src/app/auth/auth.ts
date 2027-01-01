import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { LoginRequest } from './models/login-request';
import { LoginResponse } from './models/login-response';
import { TenantSeleccionadoRequest } from './seleccionar/TenantSeleccionadoRequest';
import { TenantDisponibleResponse } from './models/tenant-disponible-response';
import { UsuarioSesion } from './models/usuario-sesion';

@Injectable({
  providedIn: 'root',
})
export class Auth {

  private readonly http = inject(HttpClient);

  private readonly apiUrl =
    'http://localhost:8080/api/auth';

  login(
    request: LoginRequest
  ): Observable<LoginResponse> {

    return this.http.post<LoginResponse>(
      `${this.apiUrl}/login`,
      request
    );
  }

  guardarToken(token: string): void {
    localStorage.setItem(
      'sce_token',
      token
    );
  }

  obtenerToken(): string | null {
    return localStorage.getItem(
      'sce_token'
    );
  }

  guardarContexto(
    context: 'PLATFORM' | 'TENANT'
  ): void {

    sessionStorage.setItem(
      'sce_context',
      context
    );
  }

  obtenerContexto():
    'PLATFORM' | 'TENANT' | null {

    return sessionStorage.getItem(
      'sce_context'
    ) as 'PLATFORM' | 'TENANT' | null;
  }

  guardarSelectionToken(
    token: string
  ): void {

    sessionStorage.setItem(
      'sce_selection_token',
      token
    );
  }

  obtenerSelectionToken(): string | null {

    return sessionStorage.getItem(
      'sce_selection_token'
    );
  }

  guardarTenantsDisponibles(
    tenants: TenantDisponibleResponse[]
  ): void {

    sessionStorage.setItem(
      'sce_available_tenants',
      JSON.stringify(tenants)
    );
  }

  obtenerTenantsDisponibles():
    TenantDisponibleResponse[] {

    const data =
      sessionStorage.getItem(
        'sce_available_tenants'
      );

    if (!data) {
      return [];
    }

    return JSON.parse(data);
  }

  limpiarSeleccionTenant(): void {

    sessionStorage.removeItem(
      'sce_selection_token'
    );

    sessionStorage.removeItem(
      'sce_available_tenants'
    );
  }

  cerrarSesion(): void {

    localStorage.removeItem('sce_token');

    sessionStorage.removeItem('sce_context');
    sessionStorage.removeItem('sce_selection_token');
    sessionStorage.removeItem('sce_available_tenants');
    sessionStorage.removeItem('sce_usuario');

  }

  seleccionarTenant(
    request: TenantSeleccionadoRequest
  ): Observable<LoginResponse> {

    return this.http.post<LoginResponse>(
      `${this.apiUrl}/seleccionar`,
      request
    );
  }

  guardarUsuario(usuario: UsuarioSesion): void {

    sessionStorage.setItem(
      'sce_usuario',
      JSON.stringify(usuario)
    );

  }

  obtenerUsuario(): UsuarioSesion | null {

    const data = sessionStorage.getItem(
      'sce_usuario'
    );

    if (!data) {
      return null;
    }

    return JSON.parse(data) as UsuarioSesion;
  }


}
