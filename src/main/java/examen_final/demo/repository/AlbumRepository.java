package examen_final.demo.repository;

import examen_final.demo.model.Album;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para acceder a la base de datos de álbumes.
 */
@Repository
public interface AlbumRepository extends JpaRepository<Album, Long> {
    Optional<Album> findByNombre(String nombre);
    List<Album> findByTipoLaminas(String tipoLaminas);
}
