package com.sce.platform.commercial.entity;


import com.sce.platform.commercial.enums.ProductoEstado;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)
@Table(name = "productos")
@Entity
public class Productos {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "productos_id")
    private UUID productoId;
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
    @Column(name = "codigo", length = 50)
    private String codigo;
    @Column(name = "nombre", length = 150, nullable = false)
    private String nombre;
    @Column(name = "descripcion", length = 250)
    private String descripcion;
    @Column(name = "peso_unitario", precision = 12, scale = 4)
    private BigDecimal pesoUnitario;
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", length = 20, nullable = false)
    private ProductoEstado estado =  ProductoEstado.ACTIVE;


    @CreatedDate
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion;
    @LastModifiedDate
    @Column(name = "fecha_actualizacion", nullable = false)
    private Instant  fechaModificacion;


}
