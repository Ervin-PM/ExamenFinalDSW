package examen_final.demo.controller;

import examen_final.demo.dto.CargarLaminasRequestDTO;
import examen_final.demo.dto.LaminaDTO;
import examen_final.demo.dto.LaminaFaltanteDTO;
import examen_final.demo.dto.LaminaRepetidaDTO;
import examen_final.demo.service.LaminaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para gestionar láminas de un álbum.
 * Proporciona endpoints para CRUD, carga masiva y operaciones especiales.
 */
@RestController
@RequestMapping("/albums/{albumId}/laminas")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class LaminaController {
    
    private final LaminaService laminaService;
    
    /**
     * Crea una nueva lámina en un álbum.
     */
    @PostMapping
    public ResponseEntity<LaminaDTO> crearLamina(
            @PathVariable Long albumId,
            @RequestBody LaminaDTO laminaDTO) {
        LaminaDTO laminaCreada = laminaService.crearLamina(albumId, laminaDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(laminaCreada);
    }
    
    /**
     * Obtiene una lámina por ID.
     */
    @GetMapping("/{laminaId}")
    public ResponseEntity<LaminaDTO> obtenerLaminaPorId(
            @PathVariable Long albumId,
            @PathVariable Long laminaId) {
        LaminaDTO lamina = laminaService.obtenerLaminaPorId(laminaId);
        return ResponseEntity.ok(lamina);
    }
    
    /**
     * Obtiene todas las láminas de un álbum.
     */
    @GetMapping
    public ResponseEntity<List<LaminaDTO>> obtenerLaminasPorAlbum(
            @PathVariable Long albumId) {
        List<LaminaDTO> laminas = laminaService.obtenerLaminasPorAlbum(albumId);
        return ResponseEntity.ok(laminas);
    }
    
    /**
     * Actualiza una lámina existente.
     */
    @PutMapping("/{laminaId}")
    public ResponseEntity<LaminaDTO> actualizarLamina(
            @PathVariable Long albumId,
            @PathVariable Long laminaId,
            @RequestBody LaminaDTO laminaDTO) {
        LaminaDTO laminaActualizada = laminaService.actualizarLamina(laminaId, laminaDTO);
        return ResponseEntity.ok(laminaActualizada);
    }
    
    /**
     * Incrementa en 1 la cantidad de una lámina.
     */
    @PostMapping("/{laminaId}/incrementar")
    public ResponseEntity<LaminaDTO> incrementarCantidad(
            @PathVariable Long albumId,
            @PathVariable Long laminaId) {
        LaminaDTO laminaActualizada = laminaService.incrementarCantidad(laminaId);
        return ResponseEntity.ok(laminaActualizada);
    }
    
    /**
     * Elimina una lámina.
     */
    @DeleteMapping("/{laminaId}")
    public ResponseEntity<Void> eliminarLamina(
            @PathVariable Long albumId,
            @PathVariable Long laminaId) {
        laminaService.eliminarLamina(laminaId);
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Obtiene las láminas faltantes (cantidad = 0).
     */
    @GetMapping("/faltantes")
    public ResponseEntity<List<LaminaFaltanteDTO>> obtenerLaminasFaltantes(
            @PathVariable Long albumId) {
        List<LaminaFaltanteDTO> laminasFaltantes = laminaService.obtenerLaminasFaltantes(albumId);
        return ResponseEntity.ok(laminasFaltantes);
    }
    
    /**
     * Obtiene las láminas repetidas (cantidad > 1).
     */
    @GetMapping("/repetidas")
    public ResponseEntity<List<LaminaRepetidaDTO>> obtenerLaminasRepetidas(
            @PathVariable Long albumId) {
        List<LaminaRepetidaDTO> laminasRepetidas = laminaService.obtenerLaminasRepetidas(albumId);
        return ResponseEntity.ok(laminasRepetidas);
    }
    
    /**
     * Carga láminas de forma masiva desde un listado de números.
     */
    @PostMapping("/cargar")
    public ResponseEntity<String> cargarLaminasDesdeListado(
            @PathVariable Long albumId,
            @RequestBody CargarLaminasRequestDTO request) {
        laminaService.cargarLaminasDesdeListado(albumId, request);
        return ResponseEntity.ok("Láminas cargadas exitosamente");
    }
}
