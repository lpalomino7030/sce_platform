package com.sce.platform.users.repository;

import com.sce.platform.users.entity.UsuarioPlataforma;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UsuarioPlataformaRepository extends JpaRepository<UsuarioPlataforma, UUID> {

    Optional<UsuarioPlataforma> findByUsuario_UsuarioId(UUID usuarioId);

    boolean existsByUsuario_UsuarioId(UUID usuarioId);
}