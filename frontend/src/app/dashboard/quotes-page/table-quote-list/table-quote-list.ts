import {Component, computed, input} from '@angular/core';
import {Quote, QuoteStatus} from '../model/quotes.model';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {CustomDropdown} from '../../../shared/custom-dropdown/custom-dropdown';
import {NgIcon} from '@ng-icons/core';

const STATUSES: QuoteStatus[] = [
  'Borrador',
  'Enviada',
  'En negociación',
  'Aceptada',
  'Rechazada'
];

@Component({
  selector: 'app-table-quote-list',
  imports: [DatePipe,FormsModule,CustomDropdown,NgIcon],
  templateUrl: './table-quote-list.html',
  styleUrl: './table-quote-list.css',
})
export class TableQuoteList {
  searchText: string = '';
  selectedStatus: string = '';
  selectedResponsible: string = '';
  misEstados = ['En negociación', 'Aprobada', 'Pendiente', 'Rechazada'];
  misAuthors = ['María López', 'Juan Pérez', 'otros'];


  quotes = input.required<Quote[]>();

  columns = computed(() =>
    STATUSES.map(status => ({
      titulo: status,
      quotes: this.quotes().filter(
        quote => quote.estado === status
      )
    }))
  );

  onStatusChange(estado: string): void {
    this.selectedStatus = estado;
  }

  onAuthorsChange(author: string): void {
    this.selectedResponsible = author;
  }

  clearFilters(): void {
    this.searchText = '';
    this.selectedStatus = '';
    this.selectedResponsible = '';
  }

}
