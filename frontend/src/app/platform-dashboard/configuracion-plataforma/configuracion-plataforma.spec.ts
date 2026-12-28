import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ConfiguracionPlataforma } from './configuracion-plataforma';

describe('ConfiguracionPlataforma', () => {
  let component: ConfiguracionPlataforma;
  let fixture: ComponentFixture<ConfiguracionPlataforma>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ConfiguracionPlataforma]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ConfiguracionPlataforma);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
