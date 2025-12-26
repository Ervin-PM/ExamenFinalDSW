package examen_final.demo.service;

import examen_final.demo.dto.AlbumDTO;
import examen_final.demo.exception.RecursoNoEncontradoException;
import examen_final.demo.model.Album;
import examen_final.demo.repository.AlbumRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para gestionar la lógica de negocio de los álbumes.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class AlbumService {
    
    private final AlbumRepository albumRepository;
    
    /**
     * Crea un nuevo álbum.
     */
    public AlbumDTO crearAlbum(AlbumDTO albumDTO) {
        Album album = Album.builder()
                .nombre(albumDTO.getNombre())
                .descripcion(albumDTO.getDescripcion())
                .imagen(albumDTO.getImagen())
                .fechaLanzamiento(albumDTO.getFechaLanzamiento())
                .tipoLaminas(albumDTO.getTipoLaminas())
                .totalLaminas(albumDTO.getTotalLaminas())
                .build();
        
        Album albumGuardado = albumRepository.save(album);
        return convertirADTO(albumGuardado);
    }
    
    /**
     * Obtiene un álbum por ID.
     */
    @Transactional(readOnly = true)
    public AlbumDTO obtenerAlbumPorId(Long id) {
        Album album = albumRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Álbum no encontrado con id: " + id));
        return convertirADTO(album);
    }
    
    /**
     * Obtiene todos los álbumes.
     */
    @Transactional(readOnly = true)
    public List<AlbumDTO> obtenerTodosLosAlbumes() {
        return albumRepository.findAll()
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Filtra álbumes por tipo.
     */
    @Transactional(readOnly = true)
    public List<AlbumDTO> obtenerAlbumesPorTipo(String tipo) {
        return albumRepository.findByTipoLaminas(tipo)
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Actualiza un álbum existente.
     */
    public AlbumDTO actualizarAlbum(Long id, AlbumDTO albumDTO) {
        Album album = albumRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Álbum no encontrado con id: " + id));
        
        if (albumDTO.getNombre() != null) {
            album.setNombre(albumDTO.getNombre());
        }
        if (albumDTO.getDescripcion() != null) {
            album.setDescripcion(albumDTO.getDescripcion());
        }
        if (albumDTO.getImagen() != null) {
            album.setImagen(albumDTO.getImagen());
        }
        if (albumDTO.getFechaLanzamiento() != null) {
            album.setFechaLanzamiento(albumDTO.getFechaLanzamiento());
        }
        if (albumDTO.getTipoLaminas() != null) {
            album.setTipoLaminas(albumDTO.getTipoLaminas());
        }
        if (albumDTO.getTotalLaminas() != null) {
            album.setTotalLaminas(albumDTO.getTotalLaminas());
        }
        
        album.setFechaActualizacion(LocalDateTime.now());
        Album albumActualizado = albumRepository.save(album);
        return convertirADTO(albumActualizado);
    }
    
    /**
     * Elimina un álbum.
     */
    public void eliminarAlbum(Long id) {
        Album album = albumRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Álbum no encontrado con id: " + id));
        albumRepository.delete(album);
    }
    
    /**
     * Convierte una entidad Album a DTO.
     */
    private AlbumDTO convertirADTO(Album album) {
        return AlbumDTO.builder()
                .id(album.getId())
                .nombre(album.getNombre())
                .descripcion(album.getDescripcion())
                .imagen(album.getImagen())
                .fechaLanzamiento(album.getFechaLanzamiento())
                .tipoLaminas(album.getTipoLaminas())
                .totalLaminas(album.getTotalLaminas())
                .fechaCreacion(album.getFechaCreacion())
                .fechaActualizacion(album.getFechaActualizacion())
                .build();
    }
}
