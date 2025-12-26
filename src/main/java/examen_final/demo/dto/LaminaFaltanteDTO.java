package examen_final.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para láminas faltantes (cantidad = 0).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LaminaFaltanteDTO {
    private Long id;
    private Integer numero;
    private String nombre;
    private String descripcion;
}
