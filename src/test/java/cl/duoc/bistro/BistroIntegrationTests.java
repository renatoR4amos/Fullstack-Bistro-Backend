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

    private String loginAdminAndGetToken() throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clave\":\"admin123\"}"))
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
    @DisplayName("IT02 - Carta pública (13 platos y 6 categorías) sin requerir cuenta ni contraseña")
    void testCartaPublicaSinLogin() throws Exception {
        mockMvc.perform(get("/api/v1/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(13))));

        mockMvc.perform(get("/api/v1/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(6))));
    }

    @Test
    @DisplayName("IT03 - Acceso simple al Dashboard con contraseña + JWT (/login, /me, /refresh) y bloqueo 401")
    void testAuthAdminJwtAndRefresh() throws Exception {
        // Sin token -> 401 en endpoints del Dashboard
        mockMvc.perform(get("/api/v1/auth/me")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/boletas")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/reservas")).andExpect(status().isUnauthorized());

        // Clave erronea -> 401
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clave\":\"clave_mala\"}"))
                .andExpect(status().isUnauthorized());

        // Clave correcta -> JWT ADMIN
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clave\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.rol").value("ADMIN"))
                .andReturn();

        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        String access = json.get("accessToken").asText();
        String refresh = json.get("refreshToken").asText();

        mockMvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + access))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("ADMIN"));

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    @Test
    @DisplayName("IT04 - Pedido (Checkout) público sin login con cálculo en servidor y descuento de stock")
    void testCheckoutPublico() throws Exception {
        String boletaPayload = """
                {
                  "cliente": {"nombre":"Juan","apellidos":"Pérez","correo":"juan@gmail.com"},
                  "direccion": {"calle":"Av. Prueba 100","departamento":"201","region":"RM","comuna":"Las Condes","indicaciones":"Timbre"},
                  "items": [{"id": 1, "cantidad": 1}],
                  "estado": "Aprobado"
                }
                """;
        mockMvc.perform(post("/api/v1/boletas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(boletaPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(16990))
                .andExpect(jsonPath("$.estado").value("Aprobado"));
    }

    @Test
    @DisplayName("IT05 - CRUD completo de Productos protegido por JWT ADMIN")
    void testCrudProductosAdmin() throws Exception {
        String tokenAdmin = loginAdminAndGetToken();

        // Bloqueado sin token -> 401
        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Sin Permiso\",\"precio\":5000,\"categoria\":\"Entradas\"}"))
                .andExpect(status().isUnauthorized());

        // Crear con JWT ADMIN
        String nuevoProd = """
                {"nombre":"Roll Test Bistro","precio":9500,"precioOferta":8500,"enOferta":true,"categoria":"Entradas","desc":"Test","stock":12,"stockCritico":3}
                """;
        MvcResult created = mockMvc.perform(post("/api/v1/productos")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevoProd))
                .andExpect(status().isCreated())
                .andReturn();

        long id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/v1/productos/" + id)
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Roll Editado\",\"precio\":9900,\"enOferta\":false,\"categoria\":\"Entradas\",\"desc\":\"Editado\",\"stock\":15,\"stockCritico\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Roll Editado"));

        mockMvc.perform(patch("/api/v1/productos/" + id + "/reponer")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cantidad\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(25));

        mockMvc.perform(delete("/api/v1/productos/" + id)
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("IT06 - Reserva de mesa pública sin cuenta (Crear, Consultar y Cancelar por código)")
    void testReservaPublica() throws Exception {
        String reservaBody = """
                {"nombre":"Sofía Comensal","correo":"sofia@gmail.com","telefono":"+56912345678","personas":3,"fecha":"2026-12-10","hora":"21:30","preorden":[],"totalPreorden":0}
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
                .andExpect(jsonPath("$.nombre").value("Sofía Comensal"));

        mockMvc.perform(delete("/api/v1/reservas/codigo/" + codigo))
                .andExpect(status().isNoContent());
    }
}
