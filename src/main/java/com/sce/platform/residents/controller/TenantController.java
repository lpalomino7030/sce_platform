package com.sce.platform.residents.controller;

import com.sce.platform.residents.dto.CrearTenantResponse;
import com.sce.platform.residents.dto.TenantRequest;
import com.sce.platform.residents.dto.TenantResponse;
import com.sce.platform.residents.dto.TenantUpdateRequest;
import com.sce.platform.residents.service.TenantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tenants")
public class TenantController {

    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    // Lista los tenants que no han sido dados de baja.
    @GetMapping
    public ResponseEntity<List<TenantResponse>> listar() {
        return ResponseEntity.ok(tenantService.listar());
    }

    // Registra un tenant y su propietario inicial.
    @PostMapping
    public ResponseEntity<CrearTenantResponse> crear(
         @Valid @RequestBody TenantRequest request) {

        CrearTenantResponse response =
             tenantService.crear(request);

        return ResponseEntity
             .status(HttpStatus.CREATED)
             .body(response);
    }

    // Actualiza los datos editables de un tenant.
    @PutMapping("/{id}")
    public ResponseEntity<TenantResponse> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody TenantUpdateRequest request) {
        return ResponseEntity.ok(tenantService.actualizar(id, request));
    }

    // Da de baja el tenant sin eliminar su registro.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desactivar(@PathVariable UUID id) {
        tenantService.desactivar(id);
        return ResponseEntity.noContent().build();
    }

}
