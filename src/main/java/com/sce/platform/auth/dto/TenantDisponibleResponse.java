package com.sce.platform.auth.dto;

import com.sce.platform.users.enums.UsuarioTenantRole;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Setter
@Getter
@NoArgsConstructor
public class TenantDisponibleResponse {
    private UUID id;
    private String nombre;
    private UsuarioTenantRole role;
}
