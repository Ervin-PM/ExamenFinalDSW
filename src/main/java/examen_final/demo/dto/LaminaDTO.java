package examen_final.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para transferir datos de láminas entre capas.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LaminaDTO {
    private Long id;
    private Integer numero;
    private String nombre;
    private String descripcion;
    private String imagen;
    private Integer cantidadObtenida;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private Long albumId;
}
