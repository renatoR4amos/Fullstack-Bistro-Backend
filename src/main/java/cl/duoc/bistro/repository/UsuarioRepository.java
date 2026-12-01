package cl.duoc.bistro.repository;

import cl.duoc.bistro.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByRut(String rut);
    Optional<Usuario> findByCorreoIgnoreCase(String correo);
    boolean existsByRut(String rut);
    boolean existsByCorreoIgnoreCase(String correo);
}
