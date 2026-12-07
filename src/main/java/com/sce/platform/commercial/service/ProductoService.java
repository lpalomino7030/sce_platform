package com.sce.platform.commercial.service;

import com.sce.platform.commercial.dto.ProductoRequest;
import com.sce.platform.commercial.dto.ProductoResponse;
import com.sce.platform.commercial.entity.Productos;
import com.sce.platform.commercial.enums.ProductoEstado;
import com.sce.platform.commercial.repository.ProductosRepository;
import com.sce.platform.security.AuthContext;
import com.sce.platform.security.SceAuthentication;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductoService {
    private final ProductosRepository productosRepository;

    @Transactional
    public ProductoResponse crearProducto(ProductoRequest request, SceAuthentication auth) {

        if (auth.context() != AuthContext.TENANT || auth.tenantId() == null) {
            throw new AccessDeniedException("Solo usuarios de un tenant pueden crear productos");
        }

        if (request.codigo() != null && productosRepository.existsByTenantIdAndCodigo(auth.tenantId(), request.codigo())) {
            throw new IllegalArgumentException("Ya existe un producto con ese código en esta empresa");
        }

        Productos producto = new Productos();
        producto.setTenantId(auth.tenantId());
        producto.setCodigo(request.codigo());
        producto.setNombre(request.nombre());
        producto.setDescripcion(request.descripcion());
        producto.setPesoUnitario(request.pesoUnitario());
        producto.setEstado(ProductoEstado.ACTIVE);

        Productos guardado = productosRepository.save(producto);
        return new ProductoResponse(guardado.getProductoId(),
             guardado.getCodigo(),
             guardado.getNombre(),
             guardado.getDescripcion(),
             guardado.getPesoUnitario(),
             guardado.getEstado(),
             guardado.getFechaCreacion(),
             guardado.getFechaModificacion());
    }
}
