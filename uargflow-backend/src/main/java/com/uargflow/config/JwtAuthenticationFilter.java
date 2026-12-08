package com.uargflow.config;

import com.uargflow.modules.usuario.UsuarioService;
import com.uargflow.modules.usuario.contratos.UsuarioSeguridadDTO;
import com.uargflow.utils.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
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

                // 4. Extraer el ID del usuario y cargar perfiles y permisos vigentes
                Long idUsuario = Long.parseLong(jwtUtil.obtenerIdUsuarioToken(token, jwtSecret));

                UsuarioSeguridadDTO usuario = this.usuarioService.obtenerUsuarioPorIdUsuario(idUsuario);
                List<SimpleGrantedAuthority> authorities = usuario.getPermisos().stream()
                        .map(SimpleGrantedAuthority::new).toList();
                // 5. Crear el objeto de autenticación para Spring Security
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        new UsuarioPrincipal(usuario.getIdUsuario(), usuario.getCorreo(),
                                usuario.getPerfiles(), usuario.getPermisos()), null, authorities);

                // 6. Guardarlo en el contexto de seguridad (El usuario ya está autenticado para
                // esta petición)
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        // 7. Continuar con la cadena de filtros (pase lo que pase)
        filterChain.doFilter(request, response);
    }
}
