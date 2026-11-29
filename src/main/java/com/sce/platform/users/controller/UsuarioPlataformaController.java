package com.sce.platform.users.controller;

import com.sce.platform.users.service.UsuarioPlataformaService;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UsuarioPlataformaController {

    private final UsuarioPlataformaService usuarioPlataformaService;

    public UsuarioPlataformaController(UsuarioPlataformaService usuarioPlataformaService) {
        this.usuarioPlataformaService = usuarioPlataformaService;
    }
}
