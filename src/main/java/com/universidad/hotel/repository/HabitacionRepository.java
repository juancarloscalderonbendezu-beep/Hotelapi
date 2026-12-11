package com.universidad.hotel.repository;

import com.universidad.hotel.entity.Habitacion;
import com.universidad.hotel.entity.Reserva;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface HabitacionRepository extends JpaRepository<Habitacion, Long> {
    List<Habitacion> findByEstadoTrueOrderByPrecioSolesAsc();
    List<Habitacion> findAllByOrderByNumeroAsc();
    boolean existsByNumero(String numero);

    /** Bloquea la fila de la habitacion para que dos reservas simultaneas no se pisen. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT h FROM Habitacion h WHERE h.id = :id")
    Optional<Habitacion> findByIdForUpdate(@Param("id") Long id);

    @Query("SELECT h FROM Habitacion h WHERE h.estado = true AND h.id NOT IN (" +
           "SELECT r.habitacion.id FROM Reserva r WHERE r.estado <> :cancelada " +
           "AND r.inicio < :fin AND r.fin > :inicio) ORDER BY h.precioSoles ASC")
    List<Habitacion> disponibles(@Param("inicio") LocalDateTime inicio,
                                 @Param("fin") LocalDateTime fin,
                                 @Param("cancelada") Reserva.Estado cancelada);
}
