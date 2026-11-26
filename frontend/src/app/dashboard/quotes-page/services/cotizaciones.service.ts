import { Injectable, signal } from '@angular/core';
import { Quote, QuoteStatus } from '../model/quotes.model';

const MOCK_QUOTES: Quote[] = [
  {
    codigo: 'COT-00129',
    cliente: 'Ferretería Lima S.A.C',
    emision: '2026-11-20',
    validez: '2026-12-20',
    importe: 2450,
    estado: 'En negociación',
    responsable: 'Juan Pérez'
  },
  {
    codigo: 'COT-00130',
    cliente: 'Comercial del Norte',
    emision: '2026-11-21',
    validez: '2026-12-21',
    importe: 3800,
    estado: 'Aceptada',
    responsable: 'María López'
  },
  {
    codigo: 'COT-00131',
    cliente: 'Constructora del Sur',
    emision: '2026-11-22',
    validez: '2026-12-22',
    importe: 1200,
    estado: 'Borrador',
    responsable: 'Juan Pérez'
  },
  {
    codigo: 'COT-00132',
    cliente: 'Industrias Peruanas',
    emision: '2026-11-23',
    validez: '2026-12-23',
    importe: 5600,
    estado: 'Enviada',
    responsable: 'María López'
  },
  {
    codigo: 'COT-00133',
    cliente: 'Ferretería Central',
    emision: '2026-11-24',
    validez: '2026-12-24',
    importe: 1800,
    estado: 'Rechazada',
    responsable: 'Juan Pérez'
  }
];

@Injectable({
  providedIn: 'root'
})
export class QuotesService {

  private readonly _quotes = signal<Quote[]>(MOCK_QUOTES);

  readonly quotes = this._quotes.asReadonly();

  getByStatus(status: QuoteStatus): Quote[] {
    return this._quotes().filter(
      quote => quote.estado === status
    );
  }

  updateStatus(codigo: string, status: QuoteStatus): void {
    this._quotes.update(quotes =>
      quotes.map(quote =>
        quote.codigo === codigo
          ? { ...quote, estado: status }
          : quote
      )
    );
  }

}
