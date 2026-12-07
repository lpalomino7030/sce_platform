package com.sce.platform.commercial.repository;

import com.sce.platform.commercial.entity.Productos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ProductosRepository extends JpaRepository<Productos, UUID> {

Boolean existsByTenantIdAndCodigo(UUID usuarioId, String codigo);





}
