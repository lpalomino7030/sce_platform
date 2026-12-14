import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { TenantResponse } from '../models/tenant-response';
import { TenantUpdateRequest } from '../models/tenant-update-request';
import { TenantService } from '../services/tenants';

// Muestra y administra los tenants disponibles para la plataforma.
@Component({
  selector: 'app-tenants',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './tenants.html',
  styleUrl: './tenants.css',
})
export class Tenants implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly tenantService = inject(TenantService);

  tenants: TenantResponse[] = [];
  tenantEditando: TenantResponse | null = null;
  cargando = false;
  guardando = false;
  errorMensaje = '';
  mensajeExito = '';

  formulario = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(150)]],
    razonSocial: ['', [Validators.required, Validators.maxLength(200)]],
    ruc: ['', [Validators.required, Validators.pattern(/^\d{11}$/)]],
  });

  // Carga el listado al entrar a la pantalla.
  ngOnInit(): void {
    this.cargarTenants();
  }

  // Consulta los tenants activos y visibles en el API.
  cargarTenants(): void {
    this.cargando = true;
    this.errorMensaje = '';

    this.tenantService.listarTenants().subscribe({
      next: (tenants) => {
        this.tenants = tenants;
        this.cargando = false;
      },
      error: (error: HttpErrorResponse) => {
        this.errorMensaje = this.obtenerMensajeError(
          error,
          'No se pudo cargar el listado de tenants.'
        );
        this.cargando = false;
      },
    });
  }

  // Prepara el formulario con los datos del tenant seleccionado.
  editarTenant(tenant: TenantResponse): void {
    this.tenantEditando = tenant;
    this.mensajeExito = '';
    this.errorMensaje = '';
    this.formulario.setValue({
      nombre: tenant.nombre,
      razonSocial: tenant.razonSocial,
      ruc: tenant.ruc,
    });
  }

  // Descarta los cambios que aún no se han guardado.
  cancelarEdicion(): void {
    this.tenantEditando = null;
    this.formulario.reset();
    this.errorMensaje = '';
  }

  // Valida y guarda los cambios del tenant seleccionado.
  guardarCambios(): void {
    if (!this.tenantEditando) {
      return;
    }
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }

    const request: TenantUpdateRequest = this.formulario.getRawValue();
    this.guardando = true;
    this.errorMensaje = '';
    this.mensajeExito = '';

    this.tenantService.actualizarTenant(this.tenantEditando.id, request).subscribe({
      next: (tenantActualizado) => {
        this.tenants = this.tenants.map((tenant) =>
          tenant.id === tenantActualizado.id ? tenantActualizado : tenant
        );
        this.tenantEditando = null;
        this.formulario.reset();
        this.guardando = false;
        this.mensajeExito = 'Los datos del tenant se actualizaron correctamente.';
      },
      error: (error: HttpErrorResponse) => {
        this.errorMensaje = this.obtenerMensajeError(
          error,
          'No se pudieron guardar los cambios del tenant.'
        );
        this.guardando = false;
      },
    });
  }

  // Confirma la baja lógica y retira el tenant del listado visible.
  desactivarTenant(tenant: TenantResponse): void {
    const confirmado = window.confirm(
      `¿Deseas desactivar el tenant "${tenant.nombre}"?`
    );
    if (!confirmado) {
      return;
    }

    this.errorMensaje = '';
    this.mensajeExito = '';
    this.tenantService.desactivarTenant(tenant.id).subscribe({
      next: () => {
        this.tenants = this.tenants.filter((item) => item.id !== tenant.id);
        if (this.tenantEditando?.id === tenant.id) {
          this.cancelarEdicion();
        }
        this.mensajeExito = 'El tenant se desactivó correctamente.';
      },
      error: (error: HttpErrorResponse) => {
        this.errorMensaje = this.obtenerMensajeError(
          error,
          'No se pudo desactivar el tenant.'
        );
      },
    });
  }

  // Devuelve el mensaje del API o un texto seguro para mostrar al usuario.
  private obtenerMensajeError(error: HttpErrorResponse, predeterminado: string): string {
    const mensaje = error.error?.message;
    return typeof mensaje === 'string' && mensaje.length > 0 ? mensaje : predeterminado;
  }
}
