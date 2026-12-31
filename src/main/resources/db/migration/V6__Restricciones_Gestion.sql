
CREATE UNIQUE INDEX uq_clientes_documento
    ON clientes (tenant_id, tipo_documento, numero_documento)
    WHERE numero_documento IS NOT NULL;

ALTER TABLE cotizaciones
    ADD CONSTRAINT fk_cotizaciones_cliente
        FOREIGN KEY (tenant_id, cliente_id)
            REFERENCES clientes(tenant_id, clientes_id);

CREATE TABLE cotizacion_secuencias (
    tenant_id UUID PRIMARY KEY,

    ultimo_numero BIGINT NOT NULL DEFAULT 0,

    CONSTRAINT fk_cotizacion_secuencias_tenant
        FOREIGN KEY (tenant_id)
            REFERENCES tenants(tenant_id),

    CONSTRAINT ck_cotizacion_secuencias_ultimo_numero
        CHECK (ultimo_numero >= 0)
);
