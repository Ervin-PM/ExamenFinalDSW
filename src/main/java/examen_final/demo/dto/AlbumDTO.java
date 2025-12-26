package examen_final.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO para transferir datos de álbumes entre capas.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlbumDTO {
    private Long id;
    private String nombre;
    private String descripcion;
    private String imagen;
    private LocalDateTime fechaLanzamiento;
    private String tipoLaminas;
    private Integer totalLaminas;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private List<LaminaDTO> laminas;
}
