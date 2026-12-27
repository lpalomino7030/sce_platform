import { Component, input, signal } from '@angular/core';
import { NgIcon } from '@ng-icons/core';

@Component({
  selector: 'app-card-tenant-item',
  imports: [NgIcon],
  templateUrl: './card-tenant-item.html',
  styleUrl: './card-tenant-item.css',
})
export class CardTenantItem {
  titulo = input<string>();
  icononame = input<string>();

  cantidad = input<number>(0);
  slugItem = input<string>();
}
