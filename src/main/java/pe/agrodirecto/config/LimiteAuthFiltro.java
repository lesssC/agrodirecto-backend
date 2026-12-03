package pe.agrodirecto.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Frena la fuerza bruta: máximo N intentos por minuto y por IP en las rutas de autenticación. */
@Component
@Order(0)
public class LimiteAuthFiltro extends OncePerRequestFilter {

    private static final Set<String> RUTAS = Set.of("/api/auth/login", "/api/auth/registro",
            "/api/auth/olvide-contrasena", "/api/auth/restablecer");

    private final LimitadorPorIp limitador;
    private final boolean confiarEnProxy;

    public LimiteAuthFiltro(@Value("${agrodirecto.limite-auth-por-minuto}") int limite,
            @Value("${agrodirecto.confiar-x-forwarded-for}") boolean confiarEnProxy) {
        this.limitador = new LimitadorPorIp(limite, Clock.systemUTC());
        this.confiarEnProxy = confiarEnProxy;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !"POST".equals(request.getMethod()) || !RUTAS.contains(request.getRequestURI());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        long espera = limitador.intentar(ipCliente(request));
        if (espera > 0) {
            response.setStatus(429);
            response.setHeader("Retry-After", String.valueOf(espera));
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.getWriter().write("{\"estado\":429,\"regla\":\"DEMASIADAS_PETICIONES\",\"mensaje\":\""
                    + "Demasiados intentos. Espera " + espera + " segundos e inténtalo de nuevo.\","
                    + "\"detalles\":[],\"fecha\":\"" + LocalDateTime.now(AplicacionConfig.ZONA_PERU) + "\"}");
            return;
        }
        chain.doFilter(request, response);
    }

    private String ipCliente(HttpServletRequest request) {
        if (confiarEnProxy) {
            String reenviada = request.getHeader("X-Forwarded-For");
            if (reenviada != null && !reenviada.isBlank()) {
                return reenviada.split(",")[0].trim();
            }
        }
        return request.getRemoteAddr();
    }
}