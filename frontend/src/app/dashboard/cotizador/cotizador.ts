import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import {NgIcon} from '@ng-icons/core';
import {CustomDropdown} from '../../shared/custom-dropdown/custom-dropdown';

@Component({
  selector: 'app-cotizador',
  imports: [RouterLink, NgIcon, CustomDropdown],
  templateUrl: './cotizador.html',
  styleUrl: '../quotes-page/quotes-page.css',
})
export class Cotizador {
selectedMoneda : string='';

  misMonedas =['Soles (S/.)', 'Dolares  $.'];

  onMonedaChange(moneda: string) {
    this.selectedMoneda = moneda;
  }



}
