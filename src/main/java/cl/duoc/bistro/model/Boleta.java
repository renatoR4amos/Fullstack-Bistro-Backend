package cl.duoc.bistro.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "boleta")
public class Boleta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String codigo;

    @Column(nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();

    @Column(name = "cliente_nombre", nullable = false, length = 100)
    private String clienteNombre;

    @Column(name = "cliente_apellidos", length = 100)
    private String clienteApellidos;

    @Column(name = "cliente_correo", nullable = false, length = 150)
    private String clienteCorreo;

    @Column(name = "direccion_calle", nullable = false, length = 200)
    private String direccionCalle;

    @Column(name = "direccion_depto", length = 80)
    private String direccionDepto;

    @Column(name = "direccion_region", length = 120)
    private String direccionRegion;

    @Column(name = "direccion_comuna", length = 100)
    private String direccionComuna;

    @Column(name = "direccion_indicaciones", length = 400)
    private String direccionIndicaciones;

    @Column(nullable = false)
    private Integer total = 0;

    @Column(nullable = false, length = 30)
    private String estado = "Aprobado";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @OneToMany(mappedBy = "boleta", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<DetalleBoleta> detalles = new ArrayList<>();

    public Boleta() {}

    public void addDetalle(DetalleBoleta detalle) {
        detalles.add(detalle);
        detalle.setBoleta(this);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    public String getClienteApellidos() { return clienteApellidos; }
    public void setClienteApellidos(String clienteApellidos) { this.clienteApellidos = clienteApellidos; }

    public String getClienteCorreo() { return clienteCorreo; }
    public void setClienteCorreo(String clienteCorreo) { this.clienteCorreo = clienteCorreo; }

    public String getDireccionCalle() { return direccionCalle; }
    public void setDireccionCalle(String direccionCalle) { this.direccionCalle = direccionCalle; }

    public String getDireccionDepto() { return direccionDepto; }
    public void setDireccionDepto(String direccionDepto) { this.direccionDepto = direccionDepto; }

    public String getDireccionRegion() { return direccionRegion; }
    public void setDireccionRegion(String direccionRegion) { this.direccionRegion = direccionRegion; }

    public String getDireccionComuna() { return direccionComuna; }
    public void setDireccionComuna(String direccionComuna) { this.direccionComuna = direccionComuna; }

    public String getDireccionIndicaciones() { return direccionIndicaciones; }
    public void setDireccionIndicaciones(String direccionIndicaciones) { this.direccionIndicaciones = direccionIndicaciones; }

    public Integer getTotal() { return total; }
    public void setTotal(Integer total) { this.total = total; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public List<DetalleBoleta> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleBoleta> detalles) { this.detalles = detalles; }
}
