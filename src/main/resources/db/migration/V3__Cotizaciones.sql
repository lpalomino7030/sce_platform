
-- =====================================================
-- 2. COTIZACIONES
-- =====================================================

CREATE TABLE cotizaciones (
                              cotizaciones_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                              tenant_id UUID NOT NULL,

                              codigo VARCHAR(30) NOT NULL,

                              cliente_id UUID NOT NULL,
                              responsable_id UUID NOT NULL,

                              estado VARCHAR(20) NOT NULL DEFAULT 'DRAFT',

                              fecha_emision DATE NOT NULL DEFAULT CURRENT_DATE,
                              fecha_vencimiento DATE,

                              moneda VARCHAR(3) NOT NULL,
                              observaciones TEXT,

                              subtotal NUMERIC(14,2) NOT NULL DEFAULT 0,
                              descuento NUMERIC(14,2) NOT NULL DEFAULT 0,
                              impuesto NUMERIC(14,2) NOT NULL DEFAULT 0,
                              total NUMERIC(14,2) NOT NULL DEFAULT 0,

                              fecha_creacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              fecha_actualizacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                              CHECK (descuento <= subtotal),

                                  CONSTRAINT CK_cotizacion_moneda
                                  CHECK (
                                  moneda IN (
                                  'PEN',
                                  'USD',
                                  'EUR'
                                  )
                                  ),

                                  CONSTRAINT fk_cotizaciones_tenant
                                  FOREIGN KEY (tenant_id)
                                  REFERENCES tenants(tenant_id),

                              CONSTRAINT fk_cotizaciones_responsable
                                  FOREIGN KEY (tenant_id, responsable_id)
                                      REFERENCES usuarios_tenants(tenant_id, usuario_id),

                              CONSTRAINT uq_cotizaciones_tenant_codigo
                                  UNIQUE (tenant_id, codigo),

                              CONSTRAINT uq_cotizaciones_tenant_id
                                  UNIQUE (tenant_id, cotizaciones_id),

                              CONSTRAINT ck_cotizaciones_estado
                                  CHECK (
                                      estado IN (
                                                 'DRAFT',
                                                 'SENT',
                                                 'ACCEPTED',
                                                 'REJECTED',
                                                 'NEGOTIATION',
                                                 'EXPIRED',
                                                 'CANCELED'
                                          )
                                      ),

                              CONSTRAINT ck_cotizaciones_importes
                                  CHECK (
                                      subtotal >= 0
                                          AND descuento >= 0
                                          AND impuesto >= 0
                                          AND total >= 0
                                      ),

                                      CONSTRAINT ck_cotizaciones_fechas
                                      CHECK (
                                      fecha_vencimiento IS NULL
                                      OR fecha_vencimiento >= fecha_emision
                                      )
);


-- =====================================================
-- 3. DETALLES DE COTIZACIÓN
-- =====================================================

CREATE TABLE cotizacion_detalles (
                                     cotizacion_detalles_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                     tenant_id UUID NOT NULL,
                                     cotizaciones_id UUID NOT NULL,

                                     productos_id UUID,

                                     descripcion VARCHAR(250) NOT NULL,
                                     unidad_medida VARCHAR(10) NOT NULL,

                                     cantidad NUMERIC(14,3) NOT NULL,
                                     precio_unitario NUMERIC(14,4) NOT NULL,

                                     descuento NUMERIC(14,2) NOT NULL DEFAULT 0,
                                     porcentaje_impuesto NUMERIC(5,2) NOT NULL DEFAULT 0,

                                     subtotal NUMERIC(14,2) NOT NULL,
                                     total NUMERIC(14,2) NOT NULL,

                                     CONSTRAINT fk_detalles_cotizacion
                                         FOREIGN KEY (tenant_id, cotizaciones_id)
                                             REFERENCES cotizaciones(tenant_id, cotizaciones_id),

                                     CONSTRAINT fk_detalles_producto
                                         FOREIGN KEY (tenant_id, productos_id)
                                             REFERENCES productos(tenant_id, productos_id),

                                     CONSTRAINT ck_detalles_cantidad
                                         CHECK (cantidad > 0),

                                     CONSTRAINT ck_detalles_precio
                                         CHECK (precio_unitario >= 0),

                                     CONSTRAINT ck_detalles_descuento
                                         CHECK (descuento >= 0),

                                     CONSTRAINT ck_detalles_impuesto
                                         CHECK (porcentaje_impuesto >= 0),

                                     CONSTRAINT ck_detalles_importes
                                         CHECK (subtotal >= 0 AND total >= 0)
);

