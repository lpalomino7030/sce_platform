import { Component, input, computed } from '@angular/core';
import {KanbanCardReports} from './kanban-card-reports/kanban-card-reports';
import {Quote, QuoteStatus} from '../model/quotes.model';
import {FormsModule} from '@angular/forms';

const STATUSES: QuoteStatus[] = [
  'Borrador',
  'Enviada',
  'En negociación',
  'Aceptada',
  'Rechazada'
];
@Component({
  selector: 'app-kanban-quote-list',
  imports: [KanbanCardReports,FormsModule ],
  templateUrl: './kanban-quote-list.html',
  styleUrl: './kanban-quote-list.css',
})
export class KanbanQuoteList {

  quotes = input.required<Quote[]>();

  columns = computed(() =>
    STATUSES.map(status => ({
      titulo: status,
      quotes: this.quotes().filter(
        quote => quote.estado === status
      )
    }))
  );

}
