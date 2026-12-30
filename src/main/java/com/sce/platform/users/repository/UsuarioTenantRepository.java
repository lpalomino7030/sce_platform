package com.sce.platform.users.repository;

import com.sce.platform.users.entity.Usuario;
import com.sce.platform.users.entity.UsuarioTenant;
import com.sce.platform.users.entity.UsuarioTenantId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface UsuarioTenantRepository extends JpaRepository<UsuarioTenant, UsuarioTenantId> {

    boolean existsByIdTenantIdAndIdUsuarioId (UUID tenantId, UUID usuarioId);
    List<UsuarioTenant> findByUsuario(Usuario usuario);

    boolean existsByIdentificadorSce(String identificadorSce);
    Optional<UsuarioTenant> findByIdentificadorSce(String identificadorSce);

    long countByIdUsuarioId(UUID usuarioId);

    Optional<UsuarioTenant> findByIdUsuarioIdAndIdTenantId(
            UUID usuarioId,
            UUID tenantId
    );

    boolean existsByUsuario_UsuarioId(UUID usuarioId);
}
