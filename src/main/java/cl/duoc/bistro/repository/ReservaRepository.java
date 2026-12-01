package cl.duoc.bistro.repository;

import cl.duoc.bistro.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    Optional<Reserva> findByCodigoIgnoreCase(String codigo);
    List<Reserva> findAllByOrderByCreadoEnDesc();
}
