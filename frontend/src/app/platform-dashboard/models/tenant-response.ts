// Estados admitidos por el API para un tenant.
export type TenantEstado = 'ACTIVE' | 'SUSPENDED' | 'INACTIVE';

export interface TenantResponse {
  id: string;
  nombre: string;
  razonSocial: string;
  ruc: string;
  slug: string;
  estado: TenantEstado;
}
