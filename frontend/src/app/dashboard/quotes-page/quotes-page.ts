import { Component, inject, computed, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { QuotesService } from './services/cotizaciones.service';
import { TableQuoteList } from './table-quote-list/table-quote-list';
import { KanbanQuoteList } from './kanban-quote-list/kanban-quote-list';
import { CardQuotesReports } from './table-quote-list/card-quotes-reports/card-quotes-reports';
import { NgIcon } from '@ng-icons/core';
import { QuoteFilters } from './model/quotes.model';
import {FiltersHeader} from './filters-header/filters-header';
type ViewMode = 'Tabla' | 'Kanban';
@Component({
  selector: 'app-quotes-page',
  imports: [RouterLink, CardQuotesReports, TableQuoteList, KanbanQuoteList,NgIcon, FiltersHeader],
  templateUrl: './quotes-page.html',
  styleUrl: './quotes-page.css',
})
export class QuotesPage {

  private quotesService = inject(QuotesService);


  selectedVista = signal<ViewMode>('Tabla');

  quotes = this.quotesService.quotes;

  onChangeVista(vista: ViewMode): void {
    this.selectedVista.set(vista);
  }


  filters = signal<QuoteFilters>({
    search: '',
    status: '',
    responsible: ''
  });

  availableStatuses = computed(() => {

    const statuses = this.quotes().map(
      quote => quote.estado
    );

    return [...new Set(statuses)];

  });

  availableResponsibles = computed(() => {

    const responsibles = this.quotes().map(
      quote => quote.responsable
    );

    return [...new Set(responsibles)];

  });

  filteredQuotes = computed(() => {

    const filters = this.filters();
    const search = filters.search.toLowerCase().trim();

    return this.quotes().filter(quote => {

      const matchesSearch =
        quote.codigo.toLowerCase().includes(search) ||
        quote.cliente.toLowerCase().includes(search) ||
        quote.responsable.toLowerCase().includes(search) ||
        quote.estado.toLowerCase().includes(search);

      const matchesStatus =
        !filters.status ||
        quote.estado === filters.status;

      const matchesResponsible =
        !filters.responsible ||
        quote.responsable === filters.responsible;

      return (
        matchesSearch &&
        matchesStatus &&
        matchesResponsible
      );

    });

  });

  onFiltersChange(filters: QuoteFilters): void {
    console.log('Filtros recibidos:', filters);

    this.filters.set(filters);
  }

  clearFilters(): void {
    this.filters.set({
      search: '',
      status: '',
      responsible: ''
    });
  }
}
