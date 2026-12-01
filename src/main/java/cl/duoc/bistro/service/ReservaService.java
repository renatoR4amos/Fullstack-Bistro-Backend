package cl.duoc.bistro.service;

import cl.duoc.bistro.dto.ReservaDTOs.*;
import cl.duoc.bistro.model.Reserva;
import cl.duoc.bistro.repository.ReservaRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class ReservaService {

    private static final String ALPHANUM = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final ReservaRepository reservaRepository;
    private final ObjectMapper objectMapper;

    public ReservaService(ReservaRepository reservaRepository, ObjectMapper objectMapper) {
        this.reservaRepository = reservaRepository;
        this.objectMapper = objectMapper;
    }

    public List<ReservaResponse> listarTodas() {
        return reservaRepository.findAllByOrderByCreadoEnDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    public ReservaResponse obtenerPorCodigo(String codigo) {
        Reserva r = reservaRepository.findByCodigoIgnoreCase(codigo.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró reserva con código: " + codigo));
        return toResponse(r);
    }

    @Transactional
    public ReservaResponse crear(ReservaRequest req) {
        Reserva r = new Reserva();
        r.setCodigo(generarCodigoUnico());
        r.setNombre(req.nombre().trim());
        r.setCorreo(req.correo().trim().toLowerCase());
        r.setTelefono(req.telefono() != null ? req.telefono().trim() : "");
        r.setPersonas(req.personas() != null ? req.personas() : 2);
        r.setFecha(req.fecha().trim());
        r.setHora(req.hora().trim());
        r.setTotalPreorden(req.totalPreorden() != null ? req.totalPreorden() : 0);

        try {
            List<Map<String, Object>> pre = req.preorden() != null ? req.preorden() : Collections.emptyList();
            r.setPreordenJson(objectMapper.writeValueAsString(pre));
        } catch (Exception e) {
            r.setPreordenJson("[]");
        }

        return toResponse(reservaRepository.save(r));
    }

    @Transactional
    public void eliminarPorId(Long id) {
        if (!reservaRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada.");
        }
        reservaRepository.deleteById(id);
    }

    @Transactional
    public void eliminarPorCodigo(String codigo) {
        Reserva r = reservaRepository.findByCodigoIgnoreCase(codigo.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada."));
        reservaRepository.delete(r);
    }

    private String generarCodigoUnico() {
        for (int attempt = 0; attempt < 10; attempt++) {
            StringBuilder sb = new StringBuilder("RES-");
            for (int i = 0; i < 5; i++) {
                sb.append(ALPHANUM.charAt(RANDOM.nextInt(ALPHANUM.length())));
            }
            String candidate = sb.toString();
            if (reservaRepository.findByCodigoIgnoreCase(candidate).isEmpty()) {
                return candidate;
            }
        }
        return "RES-" + (System.currentTimeMillis() % 100000);
    }

    private ReservaResponse toResponse(Reserva r) {
        List<Map<String, Object>> preorden = Collections.emptyList();
        if (r.getPreordenJson() != null && !r.getPreordenJson().isBlank()) {
            try {
                preorden = objectMapper.readValue(r.getPreordenJson(), new TypeReference<>() {});
            } catch (Exception ignored) {}
        }
        return new ReservaResponse(
                r.getId(),
                r.getCodigo(),
                r.getNombre(),
                r.getCorreo(),
                r.getTelefono(),
                r.getPersonas(),
                r.getFecha(),
                r.getHora(),
                preorden,
                r.getTotalPreorden()
        );
    }
}
