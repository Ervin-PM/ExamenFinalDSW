package examen_final.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO para solicitar la carga masiva de láminas.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CargarLaminasRequestDTO {
    private List<Integer> numeros;
}
