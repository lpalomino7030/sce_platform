
-- =====================================================
-- 1. PRODUCTOS
-- =====================================================

CREATE TABLE productos (
                           productos_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                           tenant_id UUID NOT NULL,

                           codigo VARCHAR(50),
                           nombre VARCHAR(150) NOT NULL,
                           descripcion VARCHAR(250),
                           unidad_medida VARCHAR(10) NOT NULL,

                           estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

                           fecha_creacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           fecha_actualizacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                           CONSTRAINT fk_productos_tenant
                               FOREIGN KEY (tenant_id)
                                   REFERENCES tenants(id),

                           CONSTRAINT uq_productos_tenant_codigo
                               UNIQUE (tenant_id, codigo),

                           CONSTRAINT uq_productos_tenant_id
                               UNIQUE (tenant_id, productos_id),

                           CONSTRAINT ck_productos_estado
                               CHECK (estado IN ('ACTIVE', 'INACTIVE'))
);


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

                              CHECK (descuento <= subtotal)

                              CONSTRAINT CK_cotizacion_moneda
                              CHECK (
                              moneda IN (
                              'PEN',
                              'USD',
                              'EUR'
                              )
                              )

                              CONSTRAINT fk_cotizaciones_tenant
                                  FOREIGN KEY (tenant_id)
                                      REFERENCES tenants(id),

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
                                      )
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


-- =====================================================
-- 4. ALMACENES
-- =====================================================

CREATE TABLE almacenes (
                           almacenes_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                           tenant_id UUID NOT NULL,

                           nombre VARCHAR(150) NOT NULL,
                           descripcion VARCHAR(250),

                           estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

                           fecha_creacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                           CONSTRAINT fk_almacenes_tenant
                               FOREIGN KEY (tenant_id)
                                   REFERENCES tenants(id),

                           CONSTRAINT uq_almacenes_tenant_id
                               UNIQUE (tenant_id, almacenes_id),

                           CONSTRAINT ck_almacenes_estado
                               CHECK (estado IN ('ACTIVE', 'INACTIVE'))
);


-- =====================================================
-- 5. INVENTARIO
-- =====================================================

CREATE TABLE inventario (
                            tenant_id UUID NOT NULL,

                            almacenes_id UUID NOT NULL,
                            productos_id UUID NOT NULL,

                            cantidad_disponible NUMERIC(14,3) NOT NULL DEFAULT 0,

                            fecha_actualizacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                            CONSTRAINT pk_inventario
                                PRIMARY KEY (almacenes_id, productos_id),

                            CONSTRAINT fk_inventario_almacen
                                FOREIGN KEY (tenant_id, almacenes_id)
                                    REFERENCES almacenes(tenant_id, almacenes_id),

                            CONSTRAINT fk_inventario_producto
                                FOREIGN KEY (tenant_id, productos_id)
                                    REFERENCES productos(tenant_id, productos_id),

                            CONSTRAINT ck_inventario_cantidad
                                CHECK (cantidad_disponible >= 0)
);


-- =====================================================
-- 6. MOVIMIENTOS DE INVENTARIO
-- =====================================================

CREATE TABLE movimientos_inventario (
                                        movimientos_inventario_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                        tenant_id UUID NOT NULL,

                                        almacenes_id UUID NOT NULL,
                                        productos_id UUID NOT NULL,

                                        usuario_id UUID NOT NULL,

                                        tipo VARCHAR(20) NOT NULL,

                                        cantidad NUMERIC(14,3) NOT NULL,

                                        motivo VARCHAR(250),

                                        fecha_movimiento TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                        CONSTRAINT fk_movimientos_inventario_almacen
                                            FOREIGN KEY (tenant_id, almacenes_id)
                                                REFERENCES almacenes(tenant_id, almacenes_id),

                                        CONSTRAINT fk_movimientos_inventario_producto
                                            FOREIGN KEY (tenant_id, productos_id)
                                                REFERENCES productos(tenant_id, productos_id),

                                        CONSTRAINT fk_movimientos_inventario_usuario
                                            FOREIGN KEY (tenant_id, usuario_id)
                                                REFERENCES usuarios_tenants(tenant_id, usuario_id),

                                        CONSTRAINT ck_movimientos_inventario_tipo
                                            CHECK (tipo IN ('ENTRY', 'EXIT', 'ADJUSTMENT')),

                                        CONSTRAINT ck_movimientos_inventario_cantidad
                                            CHECK (cantidad > 0)
);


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
                                  REFERENCES tenants(id),

                          CONSTRAINT uq_clientes_tenant_id
                              UNIQUE (tenant_id, clientes_id),

                          CONSTRAINT ck_clientes_estado
                              CHECK (estado IN ('ACTIVE', 'INACTIVE'))
);


-- =====================================================
-- 8. RESTRICCIÓN DE DOCUMENTO DE CLIENTES
-- =====================================================

CREATE UNIQUE INDEX uq_clientes_documento
    ON clientes (tenant_id, tipo_documento, numero_documento)
    WHERE numero_documento IS NOT NULL;


-- =====================================================
-- 9. RELACIÓN COTIZACIONES - CLIENTES
-- =====================================================

ALTER TABLE cotizaciones
    ADD CONSTRAINT fk_cotizaciones_cliente
        FOREIGN KEY (tenant_id, cliente_id)
            REFERENCES clientes(tenant_id, clientes_id);

-- =====================================================
-- 9. RELACIÓN COTIZACIONES - SECUENCIA
-- =====================================================
CREATE TABLE cotizacion_secuencias (
   tenant_id UUID PRIMARY KEY,

   ultimo_numero BIGINT NOT NULL DEFAULT 0,

   CONSTRAINT fk_cotizacion_secuencias_tenant
       FOREIGN KEY (tenant_id)
           REFERENCES tenants(id),

   CONSTRAINT ck_cotizacion_secuencias_ultimo_numero
       CHECK (ultimo_numero >= 0)
);

--
-- INSERT INTO cotizacion_secuencias (
--     tenant_id,
--     ultimo_numero
-- )
-- VALUES (
--            :tenantId,
--            1
--        )
--     ON CONFLICT (tenant_id)
-- DO UPDATE SET
--     ultimo_numero = cotizacion_secuencias.ultimo_numero + 1
--            RETURNING ultimo_numero;
--
-- NOMB String codigo = String.format("COT-%06d", numero);

-- =====================================================
-- ALTER TABLE cotizacion_secuencias
--    ADD COLUMN prefijo VARCHAR(10) NOT NULL DEFAULT 'COT';
-- =====================================================