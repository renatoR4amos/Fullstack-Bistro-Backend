package cl.duoc.bistro.repository;

import cl.duoc.bistro.model.Boleta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {
    Optional<Boleta> findByCodigo(String codigo);
    List<Boleta> findAllByOrderByFechaDesc();
    List<Boleta> findByUsuarioIdOrderByFechaDesc(Long usuarioId);
    List<Boleta> findByClienteCorreoIgnoreCaseOrderByFechaDesc(String correo);
    long countByUsuarioId(Long usuarioId);
}
