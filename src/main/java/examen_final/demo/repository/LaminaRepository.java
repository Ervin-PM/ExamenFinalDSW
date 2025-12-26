package examen_final.demo.repository;

import examen_final.demo.model.Lamina;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para acceder a la base de datos de láminas.
 */
@Repository
public interface LaminaRepository extends JpaRepository<Lamina, Long> {
    List<Lamina> findByAlbumId(Long albumId);
    Optional<Lamina> findByAlbumIdAndNumero(Long albumId, Integer numero);
    
    /**
     * Obtiene las láminas sin conseguir (cantidad = 0) ordenadas por número.
     */
    @Query("SELECT l FROM Lamina l WHERE l.album.id = :albumId AND l.cantidadObtenida = 0 ORDER BY l.numero")
    List<Lamina> findLaminasFaltantes(@Param("albumId") Long albumId);

    /**
     * Obtiene las láminas repetidas (cantidad > 1) ordenadas por número.
     */
    @Query("SELECT l FROM Lamina l WHERE l.album.id = :albumId AND l.cantidadObtenida > 1 ORDER BY l.numero")
    List<Lamina> findLaminasRepetidas(@Param("albumId") Long albumId);
}
