package com.sce.platform.residents.dto;

import com.sce.platform.residents.enums.TenantEstado;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor

public class TenantResponse
{
    private UUID id;
    private String nombre;
    private String razonSocial;
    private String ruc;
    private String slug;
    private TenantEstado estado;

    public TenantResponse(UUID tenantId, String nombre, String razonSocial, String ruc,String slug, TenantEstado estado){
        this.id = tenantId;
        this.nombre = nombre;
        this.razonSocial = razonSocial;
        this.ruc = ruc;
        this.slug = slug;
        this.estado = estado;

    }

}
