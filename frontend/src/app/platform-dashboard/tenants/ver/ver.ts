import { Component } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-ver',
  imports: [],
  templateUrl: './ver.html',
  styleUrl: './ver.css',
})
export class TenantVer {
  tenantId: string | null = null;

  constructor(private route: ActivatedRoute){}


  ngOnInit():void{
    this.tenantId = this.route.snapshot.paramMap.get('id');
    console.log('id recibido:', this.tenantId);
  }





}
