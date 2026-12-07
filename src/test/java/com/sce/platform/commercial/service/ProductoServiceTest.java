package com.sce.platform.commercial.service;

import com.sce.platform.commercial.dto.ProductoRequest;
import com.sce.platform.commercial.repository.ProductosRepository;
import com.sce.platform.security.SceAuthentication;
import com.sce.platform.users.enums.UsuarioTenantRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductosRepository  productosRepository;

    @InjectMocks
    private ProductoService productoService;

    private UUID tenantId;
    private UUID usuarioId;
    private SceAuthentication authTenant;

    @BeforeEach
    void setUp() {
        tenantId = UUID.randomUUID();
        usuarioId = UUID.randomUUID();
        authTenant = SceAuthentication.tenant(usuarioId, tenantId, UsuarioTenantRole.ADMIN);
    }


    @Test
    @DisplayName("Debe crear un producto correctamente cuando los datos son validos")
    void crearProducto_Exito() {
        ProductoRequest request = new ProductoRequest(
             "PER-001",
             "Perno Hexagonal 1/2",
             "Perno de acero inoxidable",
             new BigDecimal("0.0450")
        );
    }
}