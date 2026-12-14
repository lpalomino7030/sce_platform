import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';

import { TenantService } from './tenants';

describe('TenantService', () => {
  let service: TenantService;
  let httpTesting: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(TenantService);
    httpTesting = TestBed.inject(HttpTestingController);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('lists tenants from the API', () => {
    service.listarTenants().subscribe((tenants) => expect(tenants).toEqual([]));

    httpTesting.expectOne('http://localhost:8080/api/tenants').flush([]);
  });

  it('updates tenant data', () => {
    const request = { nombre: 'Nueva empresa', razonSocial: 'Nueva S.A.C.', ruc: '20123456789' };
    service.actualizarTenant('tenant-1', request).subscribe();

    const httpRequest = httpTesting.expectOne('http://localhost:8080/api/tenants/tenant-1');
    expect(httpRequest.request.method).toBe('PUT');
    expect(httpRequest.request.body).toEqual(request);
    httpRequest.flush({
      id: 'tenant-1',
      ...request,
      slug: 'nueva-empresa',
      estado: 'ACTIVE',
    });
  });

  it('deactivates a tenant through the API', () => {
    service.desactivarTenant('tenant-1').subscribe();

    const httpRequest = httpTesting.expectOne('http://localhost:8080/api/tenants/tenant-1');
    expect(httpRequest.request.method).toBe('DELETE');
    httpRequest.flush(null);
  });

  afterEach(() => {
    httpTesting.verify();
  });
});
