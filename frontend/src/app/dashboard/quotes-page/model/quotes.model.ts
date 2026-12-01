export type QuoteStatus =
   | 'DRAFT'
   | 'SENT'
   | 'ACCEPTED'
   | 'REJECTED'
   | 'NEGOTIATION'
   | 'EXPIRED'
   | 'CANCELED';

export interface Quote {
  codigo: string;
  cliente: string;
  emision: string;
  validez: string;
  importe: number;
  estado: QuoteStatus;
  responsable: string;
}
export interface QuoteFilters {
  search: string;
  status: QuoteStatus | '';
  responsible: string;
}
