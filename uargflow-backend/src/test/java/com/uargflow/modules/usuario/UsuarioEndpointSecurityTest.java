package com.uargflow.modules.usuario;

import com.uargflow.config.JwtAuthenticationFilter;
import com.uargflow.config.SecurityConfig;
import com.uargflow.modules.auth.JwtRevocadoService;
import com.uargflow.modules.usuario.contratos.UsuarioTablaDTO;
import com.uargflow.utils.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = UsuarioController.class, properties = "LOG_LEVEL=INFO")
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class UsuarioEndpointSecurityTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private UsuarioService usuarioService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private JwtRevocadoService jwtRevocadoService;

    @Test
    void leerUsuariosRequierePermisoYDevuelvePagina() throws Exception {
        when(usuarioService.listarUsuarios(any())).thenReturn(new PageImpl<>(List.of(
                new UsuarioTablaDTO(7L, "Ana", "ana@example.com", Set.of("ADMIN"))),
                PageRequest.of(0, 20), 1));

        mvc.perform(get("/usuarios?page=0&size=20")
                        .with(user("ana").authorities(new SimpleGrantedAuthority(PermisosUsuario.LEER))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id_usuario").value(7))
                .andExpect(jsonPath("$.content[0].idUsuario").doesNotExist())
                .andExpect(jsonPath("$.content[0].nombre").value("Ana"))
                .andExpect(jsonPath("$.content[0].email").value("ana@example.com"))
                .andExpect(jsonPath("$.content[0].perfiles[0]").value("ADMIN"))
                .andExpect(jsonPath("$.page.total_elements").value(1))
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.size").value(20))
                .andExpect(jsonPath("$.page.total_pages").value(1))
                .andExpect(jsonPath("$.page.totalElements").doesNotExist())
                .andExpect(jsonPath("$.totalElements").doesNotExist());
    }

    @Test
    void sinPermisoLeerNoAccedeAlListado() throws Exception {
        mvc.perform(get("/usuarios").with(user("ana").authorities(
                        new SimpleGrantedAuthority(PermisosUsuario.CREAR))))
                .andExpect(status().isForbidden());

        verifyNoInteractions(usuarioService);
    }

    @Test
    void sinAutenticacionNoAccedeAlListado() throws Exception {
        mvc.perform(get("/usuarios"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(usuarioService);
    }
}
