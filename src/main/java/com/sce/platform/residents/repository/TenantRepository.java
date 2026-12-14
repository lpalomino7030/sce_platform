package com.sce.platform.residents.repository;

import com.sce.platform.residents.entity.Tenant;
import com.sce.platform.residents.enums.TenantEstado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TenantRepository extends JpaRepository<Tenant, UUID> {
    boolean existsBySlug(String slug);
    boolean existsByRuc(String ruc);

    // Comprueba que otro tenant no tenga el mismo RUC.
    boolean existsByRucAndIdNot(String ruc, UUID id);

    // Devuelve tenants visibles y ordenados para el listado de plataforma.
    List<Tenant> findByEstadoNotOrderByNombreAsc(TenantEstado estado);
}
