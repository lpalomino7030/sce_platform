import { Injectable, inject } from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {CrearTenantResponse} from '../models/crear-tenant-response';
import {TenantRequest} from '../models/Tenant-Request';
import {TenantResponse} from '../models/tenant-response';
import { Observable } from 'rxjs';


@Injectable({
  providedIn: 'root',
})
export class TenantService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl =
    'http://localhost:8080';

  crearTenant(request: TenantRequest) {
    return this.http.post<CrearTenantResponse>(
      `${this.apiUrl}/api/tenants`,
      request
    );
  }

  listarTenants(): Observable<TenantResponse[]>{
    return this.http.get<TenantResponse[]>(
      `${this.apiUrl}/api/tenants`
    )
  }

}
