package com.sce.platform.users.repository;

import com.sce.platform.users.entity.SolicitudUsuarioTenant;
import com.sce.platform.users.enums.SolicitudIntegracionEstado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface IntegracionUsuarioRepository extends JpaRepository<SolicitudUsuarioTenant, UUID> {

    boolean existsByUsuario_UsuarioIdAndTenantSolicitante_TenantIdAndEstado(
            UUID usuarioId,
            UUID tenantSolicitanteId,
            SolicitudIntegracionEstado estado
    );

    List<SolicitudUsuarioTenant> findByTenantAutorizador_TenantIdAndEstado(
            UUID tenantAutorizadorId,
            SolicitudIntegracionEstado estado
    );

}
