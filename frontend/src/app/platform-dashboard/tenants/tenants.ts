import { Component, OnInit, output,inject } from '@angular/core';
import {
  FormBuilder,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';

import {TenantService} from '../services/tenants';
import {RouterLink, Router, ActivatedRoute} from '@angular/router';
import {TenantResponse} from '../models/tenant-response';


@Component({
  selector: 'app-tenants',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './tenants.html',
  styleUrl: './tenants.css',
})
export class Tenants {

  private tenantService = inject(TenantService);
  private router = inject(Router);
  private route = inject(ActivatedRoute)
  tenants: TenantResponse[]=[];
  cargando = true;
  errorMensaje = '';

  


  ngOnInit():void{
    this.cargarTenants();
  }

  cargarTenants():void{
    this.tenantService.listarTenants().subscribe({
      next: (data)=>{
        this.tenants = data;
        this.cargando = false;
      },
      error: (err) => {
        this.errorMensaje = err;
        this.cargando = false;
        console.error(err)
      }
    }
    );
  }

  detalleTenant(id:string):void{
    console.log(id);
    this.router.navigate(['ver', id], { relativeTo : this.route})
  }

}
