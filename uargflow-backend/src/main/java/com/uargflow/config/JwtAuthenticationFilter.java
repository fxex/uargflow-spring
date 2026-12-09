package com.uargflow.config;

import com.uargflow.modules.usuario.UsuarioService;
import com.uargflow.modules.usuario.UsuarioException;
import com.uargflow.modules.usuario.contratos.UsuarioSeguridadDTO;
import com.uargflow.modules.auth.JwtRevocadoService;
import com.uargflow.utils.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    private final UsuarioService usuarioService;
    private final JwtRevocadoService jwtRevocadoService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Obtener el header "Authorization"
        String authHeader = request.getHeader("Authorization");

        // 2. Comprobar si tiene el formato "Bearer <token>"
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7); // Quitar el "Bearer "

            // 3. Validar el token
            if (jwtUtil.validarToken(token, jwtSecret)) {
                if (jwtRevocadoService.estaRevocado(token)) {
                    SecurityContextHolder.clearContext();
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/problem+json");
                    response.setCharacterEncoding("UTF-8");
                    response.getWriter().write(
                            "{\"title\":\"Unauthorized\",\"status\":401,\"detail\":\"Token revocado\"}");
                    return;
                }

                // 4. Extraer el ID del usuario y cargar perfiles y permisos vigentes
                Long idUsuario = Long.parseLong(jwtUtil.obtenerIdUsuarioToken(token, jwtSecret));

                try {
                    UsuarioSeguridadDTO usuario = this.usuarioService.obtenerUsuarioPorIdUsuario(idUsuario);
                    List<SimpleGrantedAuthority> authorities = usuario.getPermisos().stream()
                            .map(SimpleGrantedAuthority::new).toList();
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            new UsuarioPrincipal(usuario.getIdUsuario(), usuario.getCorreo(),
                                    usuario.getPerfiles(), usuario.getPermisos()), null, authorities);
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                } catch (UsuarioException exception) {
                    if (exception.getStatus() != HttpStatus.NOT_FOUND) {
                        throw exception;
                    }
                    SecurityContextHolder.clearContext();
                }
            }
        }

        // 7. Continuar con la cadena de filtros (pase lo que pase)
        filterChain.doFilter(request, response);
    }
}
