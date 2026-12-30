
-- =====================================================
-- 7. CLIENTES
-- =====================================================

CREATE TABLE clientes (
                          clientes_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                          tenant_id UUID NOT NULL,

                          tipo_documento VARCHAR(10),
                          numero_documento VARCHAR(20),

                          nombre VARCHAR(200) NOT NULL,

                          correo VARCHAR(150),
                          telefono VARCHAR(30),
                          direccion VARCHAR(250),

                          estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

                          fecha_creacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                          CONSTRAINT fk_clientes_tenant
                              FOREIGN KEY (tenant_id)
                                  REFERENCES tenants(tenant_id),

                          CONSTRAINT uq_clientes_tenant_id
                              UNIQUE (tenant_id, clientes_id),

                          CONSTRAINT ck_clientes_estado
                              CHECK (estado IN ('ACTIVE', 'INACTIVE'))
);

