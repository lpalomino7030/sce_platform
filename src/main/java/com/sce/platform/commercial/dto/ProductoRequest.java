package com.sce.platform.commercial.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

public record ProductoRequest(
//     @NotNull(message = "El tenantId es obligatorio")
//      UUID tenantId,

      @Size(max = 50, message = "El código no puede superar los 50 caracteres")
      String codigo,

      @NotBlank(message = "El nombre es obligatorio")
      @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
      String nombre,

      @Size(max = 250, message = "La descripción no puede superar los 250 caracteres")
      String descripcion,

      @Positive(message = "El peso unitario debe ser mayor a cero")
      @Digits(integer = 8, fraction = 4, message = "El peso debe tener máximo 8 enteros y 4 decimales")
      BigDecimal pesoUnitario) {


}
