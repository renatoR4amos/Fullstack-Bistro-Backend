package cl.duoc.bistro.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reserva")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false, length = 150)
    private String correo;

    @Column(length = 40)
    private String telefono;

    @Column(nullable = false)
    private Integer personas = 2;

    @Column(nullable = false, length = 30)
    private String fecha;

    @Column(nullable = false, length = 20)
    private String hora;

    @Column(name = "preorden_json", columnDefinition = "TEXT")
    private String preordenJson;

    @Column(name = "total_preorden", nullable = false)
    private Integer totalPreorden = 0;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();

    public Reserva() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public Integer getPersonas() { return personas; }
    public void setPersonas(Integer personas) { this.personas = personas; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getHora() { return hora; }
    public void setHora(String hora) { this.hora = hora; }

    public String getPreordenJson() { return preordenJson; }
    public void setPreordenJson(String preordenJson) { this.preordenJson = preordenJson; }

    public Integer getTotalPreorden() { return totalPreorden; }
    public void setTotalPreorden(Integer totalPreorden) { this.totalPreorden = totalPreorden; }

    public LocalDateTime getCreadoEn() { return creadoEn; }
    public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }
}
