package cl.duoc.bistro.config;

import cl.duoc.bistro.model.*;
import cl.duoc.bistro.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            UsuarioRepository usuarioRepository,
            CategoriaRepository categoriaRepository,
            ProductoRepository productoRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedAdministrador();
        Map<String, Categoria> cats = seedCategorias();
        seedProductos(cats);
    }

    private void seedAdministrador() {
        if (usuarioRepository.count() > 0) return;

        Usuario admin = new Usuario();
        admin.setRut("22.007.178-2");
        admin.setNombre("Renato Ramos");
        admin.setCorreo("renato.ramos@duocuc.cl");
        admin.setPasswordHash(passwordEncoder.encode("admin123"));
        admin.setRol(Rol.ADMIN);
        admin.setTelefono("+56 9 8765 4321");
        admin.setDireccion("Av. Nueva Providencia 1881");
        admin.setRegion("Región Metropolitana de Santiago");
        admin.setComuna("Providencia");

        usuarioRepository.save(admin);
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
                crearProd("Promo 50 Piezas Mixtas", 16990, cats.get("Barcos & Mixtas"), "/img/hero-promo50.jpg",
                        "50 piezas: 10 Rolls camarón queso cebollín panko, 10 hosomaki pollo teriyaki queso panko, 10 rolls salmón palta en sésamo, 10 rolls queso crema ciboulette y 10 crispy furai."),
                crearProd("Barco Acevichado Premium", 18990, cats.get("Barcos & Mixtas"), "/img/hero-barco-acevichado.jpg",
                        "40 piezas: 10 rolls acevichados en ají amarillo, 10 rolls tempura camarón, 10 rolls salmón palta, 10 niguiris salmón flambeado al soplete y salsa unagi."),
                crearProd("Moly Signature Burger", 9990, cats.get("Burger & Grill"), "/img/moly_burger_signature.jpg",
                        "Doble burger de vacuno 180g smash, doble cheddar americano, tocino crujiente, cebolla caramelizada y salsa tártara de la casa en pan brioche artesanal."),
                crearProd("Ceviche Mixto Tradicional", 7990, cats.get("Entradas"), "/img/hero-ceviche.jpg",
                        "Reineta fresca en cubos, camarones ecuatorianos y calamares marinados en leche de tigre al cilantro, con choclo peruano, camote glaseado y cebolla morada."),
                crearProd("Ebi Furay Crispy", 6500, cats.get("Entradas"), "/img/hero-ebi.jpg",
                        "6 camarones ecuatorianos calibre XL apanados en panko japonés, fritos al momento, acompañados de salsa agridulce teriyaki y dip de maracuyá."),
                crearProd("Handroll Pollo Tempura", 4500, cats.get("Entradas"), "/img/hero-handroll.jpg",
                        "Cono crocante apanado en panko relleno de filete de pollo tempura, abundante queso crema y cebollín fresco, bañado con salsa unagi."),
                crearProd("Gohan Salmon Palta", 8500, cats.get("Bowls & Gohan"), "/img/hero-gohan.jpg",
                        "Bowl con base de arroz sushi sazonado, 120g de salmón fresco en cubos, palta hass en abanico, queso crema philadelphia, cebollín y sésamo tostado."),
                crearProd("Bacon Cheese Burger", 8990, cats.get("Burger & Grill"), "/img/moly_burger_bacon.jpg",
                        "Carne angus 180g a la parrilla, triple lámina de queso cheddar derretido, tiras de tocino crocante y salsa barbecue artesanal en pan brioche con mantequilla."),
                crearProd("Salchipapas Supremas", 6990, cats.get("Acompanamientos"), "/img/sagrado_bajon_salchipapas.jpg",
                        "Porción abundante de papas fritas rústicas crocantes, salchichas ahumadas grilladas, queso cheddar fundido y lluvia de ciboulette fresco."),
                crearProd("Torta Imperial 100 Piezas", 25990, cats.get("Barcos & Mixtas"), "/img/hero-torta100.jpg",
                        "100 piezas premium: 20 hot rolls en panko, 20 rolls en palta, 20 rolls en salmón, 20 hosomakis mixtos y 20 bocados crispy especiales con 4 salsas."),
                crearProd("Limonada Menta Jengibre", 3500, cats.get("Bebidas"), "/img/bebida_limonada.jpg",
                        "Limonada frappé 500cc elaborada con limones naturales exprimidos al momento, hojas de menta maceradas, jengibre fresco y hielo granizado."),
                crearProd("Cerveza Artesanal Schop", 4500, cats.get("Bebidas"), "/img/bebida_cerveza.jpg",
                        "Schop 500cc de cerveza artesanal nacional estilo American Pale Ale (APA), notas cítricas, amargor balanceado y espuma cremosa servida bien fría."),
                crearProd("Bebida en Lata 350cc", 2000, cats.get("Bebidas"), "/img/bebida_lata.jpg",
                        "Lata individual de 350cc servida con vaso de hielo y rodaja de limón. Variedad a elección: Coca-Cola original, Sin Azúcar, Sprite o Fanta.")
        );
        productoRepository.saveAll(lista);
    }

    private Producto crearProd(String nombre, int precio, Categoria cat, String img, String desc) {
        Producto p = new Producto();
        p.setNombre(nombre);
        p.setPrecio(precio);
        p.setPrecioOferta(null);
        p.setEnOferta(false);
        p.setCategoria(cat);
        p.setImagen(img);
        p.setDescripcion(desc);
        p.setStock(20);
        p.setStockCritico(5);
        return p;
    }
}
