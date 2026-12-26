package com.sce.platform.residents.controller;

import com.sce.platform.residents.dto.CrearTenantResponse;
import com.sce.platform.residents.dto.TenantRequest;
import com.sce.platform.residents.dto.TenantResponse;
import com.sce.platform.residents.service.TenantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;


@RestController
@RequestMapping("/api/tenants")
public class TenantController {

    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    @PostMapping
    public ResponseEntity<CrearTenantResponse> crear(
         @Valid @RequestBody TenantRequest request) {

        CrearTenantResponse response =
             tenantService.crear(request);

        return ResponseEntity
             .status(HttpStatus.CREATED)
             .body(response);
    }



    /*
    Hay que verificar la disponibilidad de acceso dependiendo del tipo de cuenta.
    la funcion lista todos los tenants disponibles.
    */
    @GetMapping
    public ResponseEntity<List<TenantResponse>> listarTenants(){
        List<TenantResponse> response =  tenantService.listarTodosTenant();

        return ResponseEntity.ok(response);

    }


}
