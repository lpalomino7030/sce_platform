import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';

import { Tenants } from './tenants';

describe('Tenants', () => {
  let component: Tenants;
  let fixture: ComponentFixture<Tenants>;
  let httpTesting: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Tenants],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    })
    .compileComponents();

    httpTesting = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Tenants);
    component = fixture.componentInstance;
    fixture.detectChanges();
    httpTesting.expectOne('http://localhost:8080/api/tenants').flush([]);
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should display tenants returned by the API', () => {
    component.tenants = [{
      id: 'tenant-1',
      nombre: 'Empresa Demo',
      razonSocial: 'Empresa Demo S.A.C.',
      ruc: '20123456789',
      slug: 'empresa-demo',
      estado: 'ACTIVE',
    }];
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Empresa Demo');
    expect(fixture.nativeElement.textContent).toContain('20123456789');
  });

  afterEach(() => {
    httpTesting.verify();
  });
});
