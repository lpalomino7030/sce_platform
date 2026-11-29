package com.sce.platform.users.dto;

import com.sce.platform.users.enums.UsuarioEstado;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class UsuarioResponse {
    private UUID id;
    private String nombreUsuario;
    private String correo;
    private String nombres;
    private String apellidos;
    private String codigoSce;
    private UsuarioEstado estado;
    private Instant fechaCreacion;
    private Instant fechaActualizacion;
}
