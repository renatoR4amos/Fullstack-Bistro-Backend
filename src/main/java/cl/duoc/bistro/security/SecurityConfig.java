package cl.duoc.bistro.security;

import cl.duoc.bistro.dto.ApiErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final ObjectMapper objectMapper;
    private final String corsOrigins;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            ObjectMapper objectMapper,
            @Value("${app.cors.allowed-origins:http://localhost:5173,http://localhost:4173,https://bistro-demo-1.netlify.app}") String corsOrigins
    ) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.objectMapper = objectMapper;
        this.corsOrigins = corsOrigins;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    ApiErrorResponse err = new ApiErrorResponse(
                            Instant.now(), 401, "Unauthorized",
                            "Token JWT ausente, inválido o expirado.",
                            request.getRequestURI(), null
                    );
                    objectMapper.writeValue(response.getOutputStream(), err);
                })
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    ApiErrorResponse err = new ApiErrorResponse(
                            Instant.now(), 403, "Forbidden",
                            "Acceso denegado: tu rol no tiene permisos para este recurso.",
                            request.getRequestURI(), null
                    );
                    objectMapper.writeValue(response.getOutputStream(), err);
                })
            )
            .authorizeHttpRequests(auth -> auth
                // Swagger / OpenAPI / Health / H2 Console
                .requestMatchers(
                        "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**",
                        "/api/v1/health", "/h2-console/**", "/error"
                ).permitAll()

                // Auth publicos
                .requestMatchers(HttpMethod.POST, "/api/v1/auth/login", "/api/v1/auth/register", "/api/v1/auth/refresh").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/auth/me").authenticated()

                // Productos: lectura publica, stock-critico y mutaciones solo ADMIN
                .requestMatchers(HttpMethod.GET, "/api/v1/productos/stock-critico").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/v1/productos", "/api/v1/productos/ofertas", "/api/v1/productos/{id}").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/productos/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/v1/productos/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/v1/productos/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/productos/**").hasRole("ADMIN")

                // Categorias: lectura publica, mutaciones solo ADMIN
                .requestMatchers(HttpMethod.GET, "/api/v1/categorias/**").permitAll()
                .requestMatchers("/api/v1/categorias/**").hasRole("ADMIN")

                // Boletas / Ordenes: checkout y consulta por codigo publico; historial propio autenticado; lista completa ADMIN y VENDEDOR; mutacion/borrado solo ADMIN
                .requestMatchers(HttpMethod.POST, "/api/v1/boletas").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/boletas/codigo/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/boletas/mias").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/v1/boletas", "/api/v1/boletas/{id}").hasAnyRole("ADMIN", "VENDEDOR")
                .requestMatchers(HttpMethod.PUT, "/api/v1/boletas/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/boletas/**").hasRole("ADMIN")

                // Reservas: crear y consultar/cancelar por codigo publico; listado global y borrado por ID solo ADMIN
                .requestMatchers(HttpMethod.POST, "/api/v1/reservas").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/reservas/codigo/**").permitAll()
                .requestMatchers(HttpMethod.DELETE, "/api/v1/reservas/codigo/**").permitAll()
                .requestMatchers("/api/v1/reservas/**").hasRole("ADMIN")

                // Usuarios: gestion exclusiva de ADMIN
                .requestMatchers("/api/v1/usuarios/**").hasRole("ADMIN")

                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        List<String> origins = Arrays.stream(corsOrigins.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        config.setAllowedOriginPatterns(origins.isEmpty() ? List.of("*") : origins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "Origin", "X-Requested-With"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
