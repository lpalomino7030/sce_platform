package com.sce.platform.residents.repository;

import com.sce.platform.residents.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.List;



@Repository
public interface TenantRepository extends JpaRepository<Tenant, UUID> {
    boolean existsBySlug(String slug);
    boolean existsByRuc(String ruc);

    
    List<Tenant> findByTenantId(UUID tenantId);

}
