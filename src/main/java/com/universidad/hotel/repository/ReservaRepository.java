package com.universidad.hotel.repository;

import com.universidad.hotel.entity.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    @Query("SELECT COUNT(r) FROM Reserva r WHERE r.habitacion.id = :habitacionId " +
           "AND r.estado <> :cancelada AND r.inicio < :fin AND r.fin > :inicio")
    long solapadas(@Param("habitacionId") Long habitacionId,
                   @Param("inicio") LocalDateTime inicio,
                   @Param("fin") LocalDateTime fin,
                   @Param("cancelada") Reserva.Estado cancelada);

    List<Reserva> findByClienteUsuarioEmailOrderByCreadoEnDesc(String email);
    List<Reserva> findAllByOrderByCreadoEnDesc();
    long countByEstado(Reserva.Estado estado);
    long countByInicioBetweenAndEstadoNot(LocalDateTime desde, LocalDateTime hasta, Reserva.Estado estado);
}
