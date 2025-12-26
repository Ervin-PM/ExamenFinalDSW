package examen_final.demo.service;

import examen_final.demo.dto.CargarLaminasRequestDTO;
import examen_final.demo.dto.LaminaDTO;
import examen_final.demo.dto.LaminaFaltanteDTO;
import examen_final.demo.dto.LaminaRepetidaDTO;
import examen_final.demo.exception.RecursoNoEncontradoException;
import examen_final.demo.model.Album;
import examen_final.demo.model.Lamina;
import examen_final.demo.repository.AlbumRepository;
import examen_final.demo.repository.LaminaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para gestionar la lógica de negocio de las láminas.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class LaminaService {
    
    private final LaminaRepository laminaRepository;
    private final AlbumRepository albumRepository;
    
    /**
     * Crea una nueva lámina en un álbum.
     */
    public LaminaDTO crearLamina(Long albumId, LaminaDTO laminaDTO) {
        Album album = albumRepository.findById(albumId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Álbum no encontrado con id: " + albumId));
        
        // Verifica si la lámina ya existe en el álbum
        laminaRepository.findByAlbumIdAndNumero(albumId, laminaDTO.getNumero())
                .ifPresent(lamina -> {
                    throw new IllegalArgumentException("La lámina número " + laminaDTO.getNumero() + " ya existe en este álbum");
                });
        
        Lamina lamina = Lamina.builder()
                .numero(laminaDTO.getNumero())
                .nombre(laminaDTO.getNombre())
                .descripcion(laminaDTO.getDescripcion())
                .imagen(laminaDTO.getImagen())
                .cantidadObtenida(laminaDTO.getCantidadObtenida() != null ? laminaDTO.getCantidadObtenida() : 0)
                .album(album)
                .build();
        
        Lamina laminaGuardada = laminaRepository.save(lamina);
        return convertirADTO(laminaGuardada);
    }
    
    /**
     * Obtiene una lámina por ID.
     */
    @Transactional(readOnly = true)
    public LaminaDTO obtenerLaminaPorId(Long laminaId) {
        Lamina lamina = laminaRepository.findById(laminaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Lámina no encontrada con id: " + laminaId));
        return convertirADTO(lamina);
    }
    
    /**
     * Obtiene todas las láminas de un álbum.
     */
    @Transactional(readOnly = true)
    public List<LaminaDTO> obtenerLaminasPorAlbum(Long albumId) {
        verificarQueAlbumExiste(albumId);
        return laminaRepository.findByAlbumId(albumId)
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Actualiza una lámina existente.
     */
    public LaminaDTO actualizarLamina(Long laminaId, LaminaDTO laminaDTO) {
        Lamina lamina = laminaRepository.findById(laminaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Lámina no encontrada con id: " + laminaId));
        
        if (laminaDTO.getNombre() != null) {
            lamina.setNombre(laminaDTO.getNombre());
        }
        if (laminaDTO.getDescripcion() != null) {
            lamina.setDescripcion(laminaDTO.getDescripcion());
        }
        if (laminaDTO.getImagen() != null) {
            lamina.setImagen(laminaDTO.getImagen());
        }
        if (laminaDTO.getCantidadObtenida() != null) {
            lamina.setCantidadObtenida(laminaDTO.getCantidadObtenida());
        }
        
        lamina.setFechaActualizacion(LocalDateTime.now());
        Lamina laminaActualizada = laminaRepository.save(lamina);
        return convertirADTO(laminaActualizada);
    }
    
    /**
     * Incrementa en 1 la cantidad obtenida de una lámina.
     */
    public LaminaDTO incrementarCantidad(Long laminaId) {
        Lamina lamina = laminaRepository.findById(laminaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Lámina no encontrada con id: " + laminaId));
        
        lamina.setCantidadObtenida(lamina.getCantidadObtenida() + 1);
        lamina.setFechaActualizacion(LocalDateTime.now());
        Lamina laminaActualizada = laminaRepository.save(lamina);
        return convertirADTO(laminaActualizada);
    }
    
    /**
     * Elimina una lámina.
     */
    public void eliminarLamina(Long laminaId) {
        Lamina lamina = laminaRepository.findById(laminaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Lámina no encontrada con id: " + laminaId));
        laminaRepository.delete(lamina);
    }
    
    /**
     * Obtiene las láminas faltantes (con cantidad = 0).
     */
    @Transactional(readOnly = true)
    public List<LaminaFaltanteDTO> obtenerLaminasFaltantes(Long albumId) {
        verificarQueAlbumExiste(albumId);
        return laminaRepository.findLaminasFaltantes(albumId)
                .stream()
                .map(this::convertirALaminaFaltanteDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Obtiene las láminas repetidas (con cantidad > 1).
     */
    @Transactional(readOnly = true)
    public List<LaminaRepetidaDTO> obtenerLaminasRepetidas(Long albumId) {
        verificarQueAlbumExiste(albumId);
        return laminaRepository.findLaminasRepetidas(albumId)
                .stream()
                .map(this::convertirALaminaRepetidaDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Carga láminas de forma masiva desde un listado de números.
     * Si la lámina existe, incrementa su cantidad. Si no, la crea.
     */
    public void cargarLaminasDesdeListado(Long albumId, CargarLaminasRequestDTO request) {
        Album album = albumRepository.findById(albumId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Álbum no encontrado con id: " + albumId));
        
        for (Integer numero : request.getNumeros()) {
            laminaRepository.findByAlbumIdAndNumero(albumId, numero)
                    .ifPresentOrElse(
                            lamina -> {
                                lamina.setCantidadObtenida(lamina.getCantidadObtenida() + 1);
                                lamina.setFechaActualizacion(LocalDateTime.now());
                                laminaRepository.save(lamina);
                            },
                            () -> {
                                Lamina nuevaLamina = Lamina.builder()
                                        .numero(numero)
                                        .cantidadObtenida(1)
                                        .album(album)
                                        .build();
                                laminaRepository.save(nuevaLamina);
                            }
                    );
        }
    }
    
    /**
     * Verifica que un álbum exista.
     */
    private void verificarQueAlbumExiste(Long albumId) {
        if (!albumRepository.existsById(albumId)) {
            throw new RecursoNoEncontradoException("Álbum no encontrado con id: " + albumId);
        }
    }
    
    /**
     * Convierte una entidad Lamina a DTO.
     */
    private LaminaDTO convertirADTO(Lamina lamina) {
        return LaminaDTO.builder()
                .id(lamina.getId())
                .numero(lamina.getNumero())
                .nombre(lamina.getNombre())
                .descripcion(lamina.getDescripcion())
                .imagen(lamina.getImagen())
                .cantidadObtenida(lamina.getCantidadObtenida())
                .fechaCreacion(lamina.getFechaCreacion())
                .fechaActualizacion(lamina.getFechaActualizacion())
                .albumId(lamina.getAlbum().getId())
                .build();
    }
    
    /**
     * Convierte una entidad Lamina a LaminaFaltanteDTO.
     */
    private LaminaFaltanteDTO convertirALaminaFaltanteDTO(Lamina lamina) {
        return LaminaFaltanteDTO.builder()
                .id(lamina.getId())
                .numero(lamina.getNumero())
                .nombre(lamina.getNombre())
                .descripcion(lamina.getDescripcion())
                .build();
    }
    
    /**
     * Convierte una entidad Lamina a LaminaRepetidaDTO.
     */
    private LaminaRepetidaDTO convertirALaminaRepetidaDTO(Lamina lamina) {
        return LaminaRepetidaDTO.builder()
                .id(lamina.getId())
                .numero(lamina.getNumero())
                .nombre(lamina.getNombre())
                .cantidadRepetida(lamina.getCantidadObtenida() - 1)
                .build();
    }
}
