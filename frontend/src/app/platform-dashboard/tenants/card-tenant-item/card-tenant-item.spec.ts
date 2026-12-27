import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CardTenantItem } from './card-tenant-item';

describe('CardTenantItem', () => {
  let component: CardTenantItem;
  let fixture: ComponentFixture<CardTenantItem>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CardTenantItem]
    })
    .compileComponents();

    fixture = TestBed.createComponent(CardTenantItem);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
