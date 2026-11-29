import { Component, output, input } from '@angular/core';
import {FormsModule} from '@angular/forms';
import {CustomDropdown} from '../../../shared/custom-dropdown/custom-dropdown';
import { QuoteFilters, QuoteStatus } from '../model/quotes.model';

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
    console.log('Estado seleccionado:', status);

    this.selectedStatus = status as QuoteFilters['status'];
    this.emitFilters();
  }

  onAuthorsChange(author: string): void {
    console.log('Responsable seleccionado:', author);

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
