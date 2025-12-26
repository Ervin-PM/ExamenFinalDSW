package examen_final.demo.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entidad que representa una lámina dentro de un álbum.
 */
@Entity
@Table(name = "laminas")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lamina {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Integer numero;
    
    @Column(length = 255)
    private String nombre;
    
    @Column(length = 500)
    private String descripcion;
    
    @Column(length = 255)
    private String imagen;
    
    @Column(name = "cantidad_obtenida", nullable = false)
    private Integer cantidadObtenida;
    
    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;
    
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "album_id", nullable = false)
    private Album album;
    
    /**
     * Establece las fechas y cantidad por defecto antes de persistir.
     */
    @PrePersist
    protected void onCreate() {
        // Establece la cantidad en 0 si no se especifica
        if (cantidadObtenida == null) {
            cantidadObtenida = 0;
        }
        fechaCreacion = LocalDateTime.now();
        fechaActualizacion = LocalDateTime.now();
    }
    
    /**
     * Actualiza la fecha de actualización antes de actualizar.
     */
    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = LocalDateTime.now();
    }
}
