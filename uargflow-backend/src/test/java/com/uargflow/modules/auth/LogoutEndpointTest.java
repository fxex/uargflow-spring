package com.uargflow.modules.auth;

import com.uargflow.config.JwtAuthenticationFilter;
import com.uargflow.config.SecurityConfig;
import com.uargflow.modules.usuario.UsuarioService;
import com.uargflow.utils.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthController.class, properties = "LOG_LEVEL=INFO")
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class LogoutEndpointTest {
    @Autowired MockMvc mvc;
    @MockitoBean UsuarioService usuarioService;
    @MockitoBean JwtUtil jwtUtil;
    @MockitoBean JwtRevocadoService revocados;

    @Test
    void cierraSesionRevocandoTokenActual() throws Exception {
        mvc.perform(post("/auth/logout")
                        .with(user("ana"))
                        .header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Sesión cerrada"));

        verify(revocados).revocar("token");
    }

    @Test
    void sinAutenticacionNoRevoca() throws Exception {
        mvc.perform(post("/auth/logout").header("Authorization", "Bearer invalido"))
                .andExpect(status().isForbidden());
        verify(revocados, never()).revocar(anyString());
    }
}
