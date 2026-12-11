package com.universidad.hotel.repository;

import com.universidad.hotel.entity.PaqueteTuristico;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaqueteRepository extends JpaRepository<PaqueteTuristico, Long> {
    List<PaqueteTuristico> findByEstadoTrueOrderByNombreAsc();
    List<PaqueteTuristico> findAllByOrderByNombreAsc();
}
