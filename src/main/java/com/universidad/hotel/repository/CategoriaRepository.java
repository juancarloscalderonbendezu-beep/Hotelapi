package com.universidad.hotel.repository;

import com.universidad.hotel.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    List<Categoria> findAllByOrderByTipoAscNombreAsc();
    List<Categoria> findByEstadoTrueOrderByTipoAscNombreAsc();
    List<Categoria> findByTipoAndEstadoTrueOrderByNombreAsc(Categoria.Tipo tipo);
}
