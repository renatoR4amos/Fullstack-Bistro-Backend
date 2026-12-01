package cl.duoc.bistro.service;

import cl.duoc.bistro.dto.AuthDTOs.UpdateUsuarioRequest;
import cl.duoc.bistro.dto.AuthDTOs.UsuarioDTO;
import cl.duoc.bistro.model.Usuario;
import cl.duoc.bistro.repository.BoletaRepository;
import cl.duoc.bistro.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BoletaRepository boletaRepository;

    public UsuarioService(UsuarioRepository usuarioRepository, BoletaRepository boletaRepository) {
        this.usuarioRepository = usuarioRepository;
        this.boletaRepository = boletaRepository;
    }

    public List<UsuarioDTO> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(u -> UsuarioDTO.fromEntity(u, boletaRepository.countByUsuarioId(u.getId())))
                .toList();
    }

    public UsuarioDTO obtenerPorId(Long id) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
        return UsuarioDTO.fromEntity(u, boletaRepository.countByUsuarioId(u.getId()));
    }

    @Transactional
    public UsuarioDTO actualizar(Long id, UpdateUsuarioRequest req) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
        if (req.nombre() != null && !req.nombre().isBlank()) u.setNombre(req.nombre().trim());
        if (req.correo() != null && !req.correo().isBlank()) u.setCorreo(req.correo().trim().toLowerCase());
        if (req.rol() != null) u.setRol(req.rol());
        if (req.telefono() != null) u.setTelefono(req.telefono());
        if (req.direccion() != null) u.setDireccion(req.direccion());
        if (req.departamento() != null) u.setDepartamento(req.departamento());
        if (req.region() != null) u.setRegion(req.region());
        if (req.comuna() != null) u.setComuna(req.comuna());
        if (req.indicaciones() != null) u.setIndicaciones(req.indicaciones());

        Usuario guardado = usuarioRepository.save(u);
        return UsuarioDTO.fromEntity(guardado, boletaRepository.countByUsuarioId(guardado.getId()));
    }

    @Transactional
    public void eliminar(Long id, String rutSolicitante) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
        if (u.getRut().equals(rutSolicitante)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No puedes eliminar tu propia cuenta activa.");
        }
        usuarioRepository.delete(u);
    }
}
