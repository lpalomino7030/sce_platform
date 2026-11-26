import { Component } from '@angular/core';
import {Quote} from '../model/quotes.model';
import {FormsModule} from '@angular/forms';
import {CustomDropdown} from '../../../shared/custom-dropdown/custom-dropdown';

@Component({
  selector: 'app-filters-header',
  imports: [FormsModule,CustomDropdown],
  templateUrl: './filters-header.html',
  styleUrl: './filters-header.css',
})
export class FiltersHeader {
  searchText: string = '';
  selectedStatus: string = '';
  selectedResponsible: string = '';

  misEstados = ['En negociación', 'Aprobada', 'Pendiente', 'Rechazada'];
  misAuthors = ['María López', 'Juan Pérez', 'otros'];

  onStatusChange(estado: string): void {
    this.selectedStatus = estado;
  }

  onAuthorsChange(author: string): void {
    this.selectedResponsible = author;
  }

  // get filteredQuotes() : Quote[]{
  //   const search = this.searchText.toLowerCase().trim();
  //
  //   return this.quotes.filter(quote => {
  //
  //     const matchesSearch =
  //       quote.codigo.toLowerCase().includes(search) ||
  //       quote.cliente.toLowerCase().includes(search) ||
  //       quote.responsable.toLowerCase().includes(search);
  //
  //     const matchesStatus =
  //       !this.selectedStatus ||
  //       quote.estado === this.selectedStatus;
  //
  //     const matchesResponsible =
  //       !this.selectedResponsible ||
  //       quote.responsable === this.selectedResponsible;
  //
  //     return matchesSearch && matchesStatus && matchesResponsible;
  //
  //   });
  // }

  clearFilters(): void {
    this.searchText = '';
    this.selectedStatus = '';
    this.selectedResponsible = '';
  }


}
