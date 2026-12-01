package cl.duoc.bistro;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BistroIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String loginAndGetToken(String identificador, String clave) throws Exception {
        String body = """
                {"identificador":"%s","clave":"%s"}
                """.formatted(identificador, clave);
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andReturn();
        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        return json.get("accessToken").asText();
    }

    @Test
    @DisplayName("IT01 - Healthcheck y OpenAPI Swagger disponibles")
    void testHealthAndSwagger() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists());
    }

    @Test
    @DisplayName("IT02 - Catálogo público de productos (13 platos) y categorías (6)")
    void testCatalogoPublico() throws Exception {
        mockMvc.perform(get("/api/v1/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(13))));

        mockMvc.perform(get("/api/v1/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(6))));
    }

    @Test
    @DisplayName("IT03 - Autenticación JWT, /me y renovación Refresh Token")
    void testAuthJwtAndRefresh() throws Exception {
        // Sin token -> 401
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized());

        // Login correcto
        String loginBody = "{\"identificador\":\"22.007.178-2\",\"clave\":\"admin123\"}";
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.rol").value("ADMIN"))
                .andReturn();

        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        String access = json.get("accessToken").asText();
        String refresh = json.get("refreshToken").asText();

        // Verificar /me con Bearer token
        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + access))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rut").value("22.007.178-2"))
                .andExpect(jsonPath("$.rol").value("ADMIN"));

        // Renovar token con /refresh
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    @Test
    @DisplayName("IT04 - RBAC Rol VENDEDOR: acceso permitido a productos y boletas, bloqueado en usuarios/CRUD")
    void testRbacVendedor() throws Exception {
        String tokenVendedor = loginAndGetToken("11.111.111-1", "bistro14");

        // Permitido: ver productos y boletas
        mockMvc.perform(get("/api/v1/productos").header("Authorization", "Bearer " + tokenVendedor))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/boletas").header("Authorization", "Bearer " + tokenVendedor))
                .andExpect(status().isOk());

        // Bloqueado (403): ver usuarios, reservas globales o crear producto
        mockMvc.perform(get("/api/v1/usuarios").header("Authorization", "Bearer " + tokenVendedor))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/reservas").header("Authorization", "Bearer " + tokenVendedor))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/productos")
                        .header("Authorization", "Bearer " + tokenVendedor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Intento\",\"precio\":5000,\"categoria\":\"Entradas\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("IT05 - RBAC Rol CLIENTE: bloqueado en endpoints administrativos, permitido en tienda y checkout")
    void testRbacClienteYCheckout() throws Exception {
        String tokenCliente = loginAndGetToken("18.456.789-0", "cliente123");

        // Bloqueado en admin
        mockMvc.perform(get("/api/v1/boletas").header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/usuarios").header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isForbidden());

        // Checkout crea boleta y descuenta stock
        String boletaPayload = """
                {
                  "cliente": {"nombre":"Pedro","apellidos":"Hacker","correo":"pedro.hacker20@example.com"},
                  "direccion": {"calle":"Av. Prueba 100","departamento":"201","region":"RM","comuna":"Cerrillos","indicaciones":"Timbre"},
                  "items": [{"id": 1, "cantidad": 1}],
                  "estado": "Aprobado"
                }
                """;
        mockMvc.perform(post("/api/v1/boletas")
                        .header("Authorization", "Bearer " + tokenCliente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(boletaPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(14990))
                .andExpect(jsonPath("$.estado").value("Aprobado"));
    }

    @Test
    @DisplayName("IT06 - CRUD completo de Productos por ADMIN")
    void testCrudProductosAdmin() throws Exception {
        String tokenAdmin = loginAndGetToken("22.007.178-2", "admin123");

        // Crear
        String nuevoProd = """
                {"nombre":"Roll Test Integracion","precio":9500,"precioOferta":8500,"enOferta":true,"categoria":"Entradas","desc":"Test","stock":12,"stockCritico":3}
                """;
        MvcResult created = mockMvc.perform(post("/api/v1/productos")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevoProd))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Roll Test Integracion"))
                .andReturn();

        long id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        // Actualizar
        String editProd = """
                {"nombre":"Roll Test Editado","precio":9900,"enOferta":false,"categoria":"Entradas","desc":"Editado","stock":15,"stockCritico":3}
                """;
        mockMvc.perform(put("/api/v1/productos/" + id)
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(editProd))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Roll Test Editado"));

        // Reponer stock
        mockMvc.perform(patch("/api/v1/productos/" + id + "/reponer")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cantidad\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(25));

        // Eliminar
        mockMvc.perform(delete("/api/v1/productos/" + id)
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("IT07 - Flujo completo de Reserva pública (Crear, Consultar por código y Cancelar)")
    void testReservaPublica() throws Exception {
        String reservaBody = """
                {"nombre":"Sofía Test","correo":"sofia@gmail.com","telefono":"+56912345678","personas":3,"fecha":"2026-12-10","hora":"21:30","preorden":[],"totalPreorden":0}
                """;
        MvcResult created = mockMvc.perform(post("/api/v1/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reservaBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo", startsWith("RES-")))
                .andReturn();

        String codigo = objectMapper.readTree(created.getResponse().getContentAsString()).get("codigo").asText();

        mockMvc.perform(get("/api/v1/reservas/codigo/" + codigo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Sofía Test"));

        mockMvc.perform(delete("/api/v1/reservas/codigo/" + codigo))
                .andExpect(status().isNoContent());
    }
}
