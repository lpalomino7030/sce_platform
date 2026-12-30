
-- =====================================================
-- 1. PRODUCTOS
-- =====================================================

CREATE TABLE productos (
                           productos_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                           tenant_id UUID NOT NULL,

                           codigo VARCHAR(50),
                           nombre VARCHAR(150) NOT NULL,
                           descripcion VARCHAR(250),
--    unidad_medida VARCHAR(10) NOT NULL,
                           peso_unitario NUMERIC(12, 4) null,

                           estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

                           fecha_creacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           fecha_actualizacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                           CONSTRAINT fk_productos_tenant
                               FOREIGN KEY (tenant_id)
                                   REFERENCES tenants(tenant_id),

                           CONSTRAINT uq_productos_tenant_codigo
                               UNIQUE (tenant_id, codigo),

                           CONSTRAINT uq_productos_tenant_id
                               UNIQUE (tenant_id, productos_id),

                           CONSTRAINT ck_productos_estado
                               CHECK (estado IN ('ACTIVE', 'INACTIVE'))
);
