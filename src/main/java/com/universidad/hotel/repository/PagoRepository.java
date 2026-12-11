package com.universidad.hotel.repository;

import com.universidad.hotel.entity.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PagoRepository extends JpaRepository<Pago, Long> {
    Optional<Pago> findByReservaId(Long reservaId);
    List<Pago> findAllByOrderByCreadoEnDesc();
    List<Pago> findByEstadoOrderByCreadoEnDesc(Pago.Estado estado);
    long countByEstado(Pago.Estado estado);

    @Query("SELECT COALESCE(SUM(p.monto), 0) FROM Pago p WHERE p.estado = :estado")
    BigDecimal sumaPorEstado(@Param("estado") Pago.Estado estado);
}
