package com.sce.platform.commercial.dto;

import com.sce.platform.commercial.enums.ProductoEstado;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProductoResponse(
     UUID productoId,
     String codigo,
     String nombre,
     String descripcion,
     BigDecimal pesoUnitario,
     ProductoEstado estado,
     Instant fechaCreacion,
     Instant fechaModificacion
)  {
}
