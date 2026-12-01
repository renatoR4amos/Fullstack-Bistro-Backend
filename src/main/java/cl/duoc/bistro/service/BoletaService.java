package cl.duoc.bistro.service;

import cl.duoc.bistro.dto.BoletaDTOs.*;
import cl.duoc.bistro.model.*;
import cl.duoc.bistro.repository.BoletaRepository;
import cl.duoc.bistro.repository.ProductoRepository;
import cl.duoc.bistro.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class BoletaService {

    private final BoletaRepository boletaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public BoletaService(
            BoletaRepository boletaRepository,
            ProductoRepository productoRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.boletaRepository = boletaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<BoletaResponse> listarTodas() {
        return boletaRepository.findAllByOrderByFechaDesc().stream()
                .map(BoletaResponse::fromEntity)
                .toList();
    }

    public List<BoletaResponse> listarPorUsuarioRut(String rut) {
        Usuario u = usuarioRepository.findByRut(rut)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
        return boletaRepository.findByUsuarioIdOrderByFechaDesc(u.getId()).stream()
                .map(BoletaResponse::fromEntity)
                .toList();
    }

    public BoletaResponse obtenerPorId(Long id) {
        Boleta b = boletaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Boleta no encontrada."));
        return BoletaResponse.fromEntity(b);
    }

    public BoletaResponse obtenerPorCodigo(String codigo) {
        Boleta b = boletaRepository.findByCodigo(codigo.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Boleta no encontrada con código: " + codigo));
        return BoletaResponse.fromEntity(b);
    }

    @Transactional
    public BoletaResponse crear(BoletaRequest req, String rutAutenticado) {
        Boleta boleta = new Boleta();
        String codigo = (req.codigo() != null && !req.codigo().isBlank())
                ? req.codigo().trim()
                : String.valueOf(ThreadLocalRandom.current().nextInt(10000000, 99999999));

        if (boletaRepository.findByCodigo(codigo).isPresent()) {
            codigo = String.valueOf(ThreadLocalRandom.current().nextInt(10000000, 99999999));
        }

        boleta.setCodigo(codigo);
        boleta.setFecha(LocalDateTime.now());
        boleta.setClienteNombre(req.cliente().nombre().trim());
        boleta.setClienteApellidos(req.cliente().apellidos() != null ? req.cliente().apellidos().trim() : "");
        boleta.setClienteCorreo(req.cliente().correo().trim().toLowerCase());

        boleta.setDireccionCalle(req.direccion().calle().trim());
        boleta.setDireccionDepto(req.direccion().departamento());
        boleta.setDireccionRegion(req.direccion().region());
        boleta.setDireccionComuna(req.direccion().comuna().trim());
        boleta.setDireccionIndicaciones(req.direccion().indicaciones());

        String estadoFinal = "Rechazado".equalsIgnoreCase(req.estado()) ? "Rechazado" : "Aprobado";
        boleta.setEstado(estadoFinal);

        if (rutAutenticado != null && !rutAutenticado.isBlank()) {
            usuarioRepository.findByRut(rutAutenticado).ifPresent(boleta::setUsuario);
        }

        int totalCalculado = 0;
        for (BoletaItemRequest itemReq : req.items()) {
            Producto producto = productoRepository.findById(itemReq.id())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Producto no encontrado ID: " + itemReq.id()));

            // Validar y descontar stock solo si el pago fue aprobado
            if ("Aprobado".equalsIgnoreCase(estadoFinal)) {
                if (producto.getStock() < itemReq.cantidad()) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "Stock insuficiente para '" + producto.getNombre() + "'. Disponible: " + producto.getStock());
                }
                producto.setStock(producto.getStock() - itemReq.cantidad());
                productoRepository.save(producto);
            }

            int precioUnitario = producto.getPrecioVigente();
            int subtotal = precioUnitario * itemReq.cantidad();
            totalCalculado += subtotal;

            DetalleBoleta det = new DetalleBoleta();
            det.setProducto(producto);
            det.setProductoNombre(producto.getNombre());
            det.setProductoImagen(producto.getImagen());
            det.setPrecioUnitario(precioUnitario);
            det.setCantidad(itemReq.cantidad());
            det.setSubtotal(subtotal);
            boleta.addDetalle(det);
        }

        boleta.setTotal(totalCalculado);
        return BoletaResponse.fromEntity(boletaRepository.save(boleta));
    }

    @Transactional
    public BoletaResponse actualizarEstado(Long id, String nuevoEstado) {
        Boleta b = boletaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Boleta no encontrada."));
        b.setEstado(nuevoEstado.trim());
        return BoletaResponse.fromEntity(boletaRepository.save(b));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!boletaRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Boleta no encontrada.");
        }
        boletaRepository.deleteById(id);
    }
}
