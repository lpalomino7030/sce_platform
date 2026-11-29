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
      ),
      icono: ['lucideFileText','lucideSend', 'lucideHandshake','lucideCircleCheckBig','lucideCircleX'],
      coloresFondo: [
        'rgb(185 191 193 / 0.33)',
        'rgb(141 239 94 / 0.74)',
        'rgb(243 231 64 / 0.95)',
        'rgb(71 125 237 / 0.74)',
        'rgb(239 78 78 / 0.84)'
      ]
    }))
  );

}
