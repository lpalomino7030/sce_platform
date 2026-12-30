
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
                                   REFERENCES tenants(tenant_id),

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
