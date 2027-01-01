import { Component, inject } from '@angular/core';
import {
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';
import { Auth } from '../auth';
import { Router } from '@angular/router';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {

  private readonly authService = inject(Auth);
  private readonly router = inject(Router);

  loginForm = new FormGroup({
    username: new FormControl('', {
      nonNullable: true,
      validators: [
        Validators.required
      ]
    }),

    password: new FormControl('', {
      nonNullable: true,
      validators: [
        Validators.required
      ]
    })
  });

  iniciarSesion(): void {

    if (this.loginForm.invalid) {
      return;
    }

    this.authService
      .login(this.loginForm.getRawValue())
      .subscribe(response => {



        // Guardamos el contexto de la sesión
        this.authService.guardarContexto(
          response.context
        );

        if (response.context === 'PLATFORM') {

          if (!response.token) {
            console.error(
              'El backend indicó PLATFORM pero no devolvió token'
            );
            return;
          }

          this.authService.guardarToken(
            response.token
          );

          console.log(
            'Sesión de plataforma iniciada'
          );

          this.router.navigate(['/platform']);

          return;
        }


        if (response.context === 'TENANT') {

          if (response.token) {

            this.authService.guardarToken(
              response.token
            );

            console.log(
              'Sesión tenant iniciada'
            );

            this.router.navigate(['/dashboard']);

            return;
          }

          if (
            response.selectionToken &&
            response.tenants
          ) {

            this.authService.guardarSelectionToken(
              response.selectionToken
            );

            this.authService.guardarTenantsDisponibles(
              response.tenants
            );

            console.log(
              'Selección de tenant requerida'
            );

            this.router.navigate(['/seleccionar']);

            return;
          }

          console.error(
            'Respuesta TENANT inválida'
          );
        }

      });
  }



}
