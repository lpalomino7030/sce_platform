import { Component, output, input } from '@angular/core';
import {FormsModule} from '@angular/forms';
import {CustomDropdown} from '../../../shared/custom-dropdown/custom-dropdown';
import { QuoteFilters, QuoteStatus } from '../model/quotes.model';

const QUOTE_STATUSES: QuoteStatus[] = [
  'Borrador',
  'Enviada',
  'En negociación',
  'Aceptada',
  'Rechazada'
];

@Component({
  selector: 'app-filters-header',
  imports: [FormsModule,CustomDropdown],
  templateUrl: './filters-header.html',
  styleUrl: './filters-header.css',
})
export class FiltersHeader {

  statuses = input<string[]>([]);
  responsibles = input<string[]>([]);

  filtersChange = output<QuoteFilters>();


  searchText = '';
  selectedStatus: QuoteFilters['status'] = '';
  selectedResponsible = '';

  emitFilters(): void {
    this.filtersChange.emit({
      search: this.searchText,
      status: this.selectedStatus,
      responsible: this.selectedResponsible
    });
  }

  onStatusChange(status: string): void {
    const validStatus = QUOTE_STATUSES.find(
      item => item === status
    );

    this.selectedStatus = validStatus ?? '';
    this.emitFilters();
  }

  onAuthorsChange(author: string): void {
    this.selectedResponsible = author;
    this.emitFilters();
  }

  clearFilters(): void {
    this.searchText = '';
    this.selectedStatus = '';
    this.selectedResponsible = '';
    this.emitFilters();
  }
}
