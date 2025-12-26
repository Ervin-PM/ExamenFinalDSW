package examen_final.demo.controller;

import examen_final.demo.dto.AlbumDTO;
import examen_final.demo.service.AlbumService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para gestionar álbumes.
 * Proporciona endpoints para CRUD completo de álbumes.
 */
@RestController
@RequestMapping("/albums")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AlbumController {
    
    private final AlbumService albumService;
    
    /**
     * Crea un nuevo álbum.
     */
    @PostMapping
    public ResponseEntity<AlbumDTO> crearAlbum(@RequestBody AlbumDTO albumDTO) {
        AlbumDTO albumCreado = albumService.crearAlbum(albumDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(albumCreado);
    }
    
    /**
     * Obtiene un álbum por su ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<AlbumDTO> obtenerAlbumPorId(@PathVariable Long id) {
        AlbumDTO album = albumService.obtenerAlbumPorId(id);
        return ResponseEntity.ok(album);
    }
    
    /**
     * Obtiene todos los álbumes.
     */
    @GetMapping
    public ResponseEntity<List<AlbumDTO>> obtenerTodosLosAlbumes() {
        List<AlbumDTO> albumes = albumService.obtenerTodosLosAlbumes();
        return ResponseEntity.ok(albumes);
    }
    
    /**
     * Filtra álbumes por tipo de láminas.
     */
    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<AlbumDTO>> obtenerAlbumesPorTipo(@PathVariable String tipo) {
        List<AlbumDTO> albumes = albumService.obtenerAlbumesPorTipo(tipo);
        return ResponseEntity.ok(albumes);
    }
    
    /**
     * Actualiza un álbum existente.
     */
    @PutMapping("/{id}")
    public ResponseEntity<AlbumDTO> actualizarAlbum(
            @PathVariable Long id,
            @RequestBody AlbumDTO albumDTO) {
        AlbumDTO albumActualizado = albumService.actualizarAlbum(id, albumDTO);
        return ResponseEntity.ok(albumActualizado);
    }
    
    /**
     * Elimina un álbum por su ID.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarAlbum(@PathVariable Long id) {
        albumService.eliminarAlbum(id);
        return ResponseEntity.noContent().build();
    }
}
