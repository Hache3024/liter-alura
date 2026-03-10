package com.hache.repository;

import com.hache.models.Autor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AutorRepository extends JpaRepository<Autor, Long> {
    Optional<Autor> findByNombreIgnoreCase(String nombre);

    List<Autor> findByAnioNacimientoLessThanEqualAndAnioFallecimientoGreaterThanEqualOrAnioNacimientoLessThanEqualAndAnioFallecimientoIsNull(
            Integer anioNacimientoConFallecimiento,
            Integer anioFallecimientoConFallecimiento,
            Integer anioNacimientoSinFallecimiento
    );
}
