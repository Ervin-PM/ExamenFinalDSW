package examen_final.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para láminas repetidas (cantidad > 1).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LaminaRepetidaDTO {
    private Long id;
    private Integer numero;
    private String nombre;
    private Integer cantidadRepetida;
}
