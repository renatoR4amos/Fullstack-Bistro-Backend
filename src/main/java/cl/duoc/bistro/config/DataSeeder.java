package cl.duoc.bistro.config;

import cl.duoc.bistro.model.*;
import cl.duoc.bistro.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final BoletaRepository boletaRepository;
    private final ReservaRepository reservaRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            UsuarioRepository usuarioRepository,
            CategoriaRepository categoriaRepository,
            ProductoRepository productoRepository,
            BoletaRepository boletaRepository,
            ReservaRepository reservaRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.boletaRepository = boletaRepository;
        this.reservaRepository = reservaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedUsuarios();
        Map<String, Categoria> cats = seedCategorias();
        seedProductos(cats);
        seedBoletaInicial();
        seedReservaInicial();
    }

    private void seedUsuarios() {
        if (usuarioRepository.count() > 0) return;

        Usuario admin = new Usuario();
        admin.setRut("22.007.178-2");
        admin.setNombre("Renato Ramos");
        admin.setCorreo("renato.ramos@duocuc.cl");
        admin.setPasswordHash(passwordEncoder.encode("admin123"));
        admin.setRol(Rol.ADMIN);
        admin.setTelefono("+56 9 8765 4321");
        admin.setDireccion("Av. Providencia 1234");
        admin.setRegion("Región Metropolitana de Santiago");
        admin.setComuna("Providencia");

        Usuario vendedor = new Usuario();
        vendedor.setRut("11.111.111-1");
        vendedor.setNombre("Vendedor Bistro");
        vendedor.setCorreo("vendedor@bistro.cl");
        vendedor.setPasswordHash(passwordEncoder.encode("bistro14"));
        vendedor.setRol(Rol.VENDEDOR);
        vendedor.setTelefono("+56 9 1111 2222");
        vendedor.setDireccion("Sucursal Bistro Central");
        vendedor.setRegion("Región Metropolitana de Santiago");
        vendedor.setComuna("Santiago Centro");

        Usuario cliente = new Usuario();
        cliente.setRut("18.456.789-0");
        cliente.setNombre("Pedro Hacker");
        cliente.setCorreo("pedro.hacker20@example.com");
        cliente.setPasswordHash(passwordEncoder.encode("cliente123"));
        cliente.setRol(Rol.CLIENTE);
        cliente.setTelefono("+56 9 9988 7766");
        cliente.setDireccion("Los Crisantemos, Edificio Norte");
        cliente.setDepartamento("Depto 603");
        cliente.setRegion("Región Metropolitana de Santiago");
        cliente.setComuna("Cerrillos");
        cliente.setIndicaciones("El martes no estaremos en el depto, pero puede dejárselo con el conserje.");

        usuarioRepository.saveAll(List.of(admin, vendedor, cliente));
    }

    private Map<String, Categoria> seedCategorias() {
        Map<String, Categoria> map = new LinkedHashMap<>();
        List<String[]> nombres = List.of(
                new String[]{"Barcos & Mixtas", "Tablas y barcos de sushi premium para compartir"},
                new String[]{"Burger & Grill", "Hamburguesas smash artesanales y parrilla"},
                new String[]{"Entradas", "Ceviches, camarones panko y handrolls"},
                new String[]{"Bowls & Gohan", "Bowls frescos de arroz sushi y proteínas"},
                new String[]{"Acompanamientos", "Papas rústicas y opciones para compartir"},
                new String[]{"Bebidas", "Limonadas artesanales, cervezas y bebidas frías"}
        );
        for (String[] pair : nombres) {
            Categoria cat = categoriaRepository.findByNombreIgnoreCase(pair[0])
                    .orElseGet(() -> categoriaRepository.save(new Categoria(pair[0], pair[1])));
            map.put(pair[0], cat);
        }
        return map;
    }

    private void seedProductos(Map<String, Categoria> cats) {
        if (productoRepository.count() > 0) return;

        List<Producto> lista = List.of(
                crearProd("Promo 50 Piezas Mixtas", 16990, 14990, true, cats.get("Barcos & Mixtas"), "/img/hero-promo50.jpg",
                        "50 piezas: 10 Rolls camarón queso cebollín panko, 10 hosomaki pollo teriyaki queso panko, 10 rolls salmón palta en sésamo, 10 rolls queso crema ciboulette y 10 crispy furai.", 25, 5),
                crearProd("Barco Acevichado Premium", 18990, 16990, true, cats.get("Barcos & Mixtas"), "/img/hero-barco-acevichado.jpg",
                        "40 piezas: 10 rolls acevichados en ají amarillo, 10 rolls tempura camarón, 10 rolls salmón palta, 10 niguiris salmón flambeado al soplete y salsa unagi.", 18, 4),
                crearProd("Moly Signature Burger", 9990, null, false, cats.get("Burger & Grill"), "/img/moly_burger_signature.jpg",
                        "Doble burger de vacuno 180g smash, doble cheddar americano, tocino crujiente, cebolla caramelizada y salsa tártara de la casa en pan brioche artesanal.", 30, 6),
                crearProd("Ceviche Mixto Tradicional", 7990, 6990, true, cats.get("Entradas"), "/img/hero-ceviche.jpg",
                        "Reineta fresca en cubos, camarones ecuatorianos y calamares marinados en leche de tigre al cilantro, con choclo peruano, camote glaseado y cebolla morada.", 15, 3),
                crearProd("Ebi Furay Crispy", 6500, null, false, cats.get("Entradas"), "/img/hero-ebi.jpg",
                        "6 camarones ecuatorianos calibre XL apanados en panko japonés, fritos al momento, acompañados de salsa agridulce teriyaki y dip de maracuyá.", 20, 5),
                crearProd("Handroll Pollo Tempura", 4500, null, false, cats.get("Entradas"), "/img/hero-handroll.jpg",
                        "Cono crocante apanado en panko relleno de filete de pollo tempura, abundante queso crema y cebollín fresco, bañado con salsa unagi.", 3, 5),
                crearProd("Gohan Salmon Palta", 8500, 7500, true, cats.get("Bowls & Gohan"), "/img/hero-gohan.jpg",
                        "Bowl con base de arroz sushi sazonado, 120g de salmón fresco en cubos, palta hass en abanico, queso crema philadelphia, cebollín y sésamo tostado.", 22, 4),
                crearProd("Bacon Cheese Burger", 8990, null, false, cats.get("Burger & Grill"), "/img/moly_burger_bacon.jpg",
                        "Carne angus 180g a la parrilla, triple lámina de queso cheddar derretido, tiras de tocino crocante y salsa barbecue artesanal en pan brioche con mantequilla.", 14, 4),
                crearProd("Salchipapas Supremas", 6990, null, false, cats.get("Acompanamientos"), "/img/sagrado_bajon_salchipapas.jpg",
                        "Porción abundante de papas fritas rústicas crocantes, salchichas ahumadas grilladas, queso cheddar fundido y lluvia de ciboulette fresco.", 2, 5),
                crearProd("Torta Imperial 100 Piezas", 25990, 22990, true, cats.get("Barcos & Mixtas"), "/img/hero-torta100.jpg",
                        "100 piezas premium: 20 hot rolls en panko, 20 rolls en palta, 20 rolls en salmón, 20 hosomakis mixtos y 20 bocados crispy especiales con 4 salsas.", 10, 2),
                crearProd("Limonada Menta Jengibre", 3500, null, false, cats.get("Bebidas"), "/img/bebida_limonada.jpg",
                        "Limonada frappé 500cc elaborada con limones naturales exprimidos al momento, hojas de menta maceradas, jengibre fresco y hielo granizado.", 40, 10),
                crearProd("Cerveza Artesanal Schop", 4500, null, false, cats.get("Bebidas"), "/img/bebida_cerveza.jpg",
                        "Schop 500cc de cerveza artesanal nacional estilo American Pale Ale (APA), notas cítricas, amargor balanceado y espuma cremosa servida bien fría.", 25, 8),
                crearProd("Bebida en Lata 350cc", 2000, null, false, cats.get("Bebidas"), "/img/bebida_lata.jpg",
                        "Lata individual de 350cc servida con vaso de hielo y rodaja de limón. Variedad a elección: Coca-Cola original, Sin Azúcar, Sprite o Fanta.", 50, 15)
        );
        productoRepository.saveAll(lista);
    }

    private Producto crearProd(String nombre, int precio, Integer precioOferta, boolean enOferta, Categoria cat, String img, String desc, int stock, int stockCritico) {
        Producto p = new Producto();
        p.setNombre(nombre);
        p.setPrecio(precio);
        p.setPrecioOferta(precioOferta);
        p.setEnOferta(enOferta);
        p.setCategoria(cat);
        p.setImagen(img);
        p.setDescripcion(desc);
        p.setStock(stock);
        p.setStockCritico(stockCritico);
        return p;
    }

    private void seedBoletaInicial() {
        if (boletaRepository.count() > 0) return;

        Usuario cliente = usuarioRepository.findByRut("18.456.789-0").orElse(null);
        List<Producto> prods = productoRepository.findAll();
        if (prods.size() < 11) return;

        Producto p1 = prods.get(0);  // Promo 50 Piezas Mixtas (14990)
        Producto p11 = prods.get(10); // Limonada Menta Jengibre (3500)
        Producto p9 = prods.get(8);   // Salchipapas Supremas (6990)

        Boleta boleta = new Boleta();
        boleta.setCodigo("20240705");
        boleta.setFecha(LocalDateTime.now().minusDays(2));
        boleta.setClienteNombre("Pedro");
        boleta.setClienteApellidos("Hacker");
        boleta.setClienteCorreo("pedro.hacker20@example.com");
        boleta.setDireccionCalle("Los Crisantemos, Edificio Norte");
        boleta.setDireccionDepto("Depto 603");
        boleta.setDireccionRegion("Región Metropolitana de Santiago");
        boleta.setDireccionComuna("Cerrillos");
        boleta.setDireccionIndicaciones("El martes no estaremos en el depto, pero puede dejárselo con el conserje.");
        boleta.setEstado("Aprobado");
        boleta.setUsuario(cliente);

        DetalleBoleta d1 = new DetalleBoleta();
        d1.setProducto(p1); d1.setProductoNombre(p1.getNombre()); d1.setProductoImagen(p1.getImagen());
        d1.setPrecioUnitario(p1.getPrecioVigente()); d1.setCantidad(1); d1.setSubtotal(p1.getPrecioVigente());

        DetalleBoleta d2 = new DetalleBoleta();
        d2.setProducto(p11); d2.setProductoNombre(p11.getNombre()); d2.setProductoImagen(p11.getImagen());
        d2.setPrecioUnitario(p11.getPrecioVigente()); d2.setCantidad(2); d2.setSubtotal(p11.getPrecioVigente() * 2);

        DetalleBoleta d3 = new DetalleBoleta();
        d3.setProducto(p9); d3.setProductoNombre(p9.getNombre()); d3.setProductoImagen(p9.getImagen());
        d3.setPrecioUnitario(p9.getPrecioVigente()); d3.setCantidad(1); d3.setSubtotal(p9.getPrecioVigente());

        boleta.addDetalle(d1);
        boleta.addDetalle(d2);
        boleta.addDetalle(d3);
        boleta.setTotal(d1.getSubtotal() + d2.getSubtotal() + d3.getSubtotal());

        boletaRepository.save(boleta);
    }

    private void seedReservaInicial() {
        if (reservaRepository.count() > 0) return;

        Reserva r = new Reserva();
        r.setCodigo("RES-DEMO1");
        r.setNombre("Camila Morales");
        r.setCorreo("camila.morales@gmail.com");
        r.setTelefono("+56 9 7788 6655");
        r.setPersonas(4);
        r.setFecha("2026-12-05");
        r.setHora("20:00");
        r.setPreordenJson("[{\"id\":1,\"nombre\":\"Promo 50 Piezas Mixtas\",\"precio\":14990,\"cantidad\":1}]");
        r.setTotalPreorden(14990);
        reservaRepository.save(r);
    }
}
