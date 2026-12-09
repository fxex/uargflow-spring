package com.uargflow.modules.perfil;

import com.uargflow.config.JwtAuthenticationFilter;
import com.uargflow.config.SecurityConfig;
import com.uargflow.modules.auth.JwtRevocadoService;
import com.uargflow.modules.perfil.contratos.PerfilDTO;
import com.uargflow.modules.perfil.contratos.PermisoDTO;
import com.uargflow.modules.usuario.UsuarioService;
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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {PerfilController.class, PermisoController.class}, properties = "LOG_LEVEL=INFO")
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, PerfilExceptionHandler.class})
class PerfilEndpointTest {
    @Autowired MockMvc mvc;
    @MockitoBean PerfilService perfilService;
    @MockitoBean PermisoService permisoService;
    @MockitoBean JwtUtil jwtUtil;
    @MockitoBean JwtRevocadoService jwtRevocadoService;
    @MockitoBean UsuarioService usuarioService;

    private static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.UserRequestPostProcessor con(String permiso) {
        return user("ana").authorities(new SimpleGrantedAuthority(permiso));
    }

    @Test
    void listaPerfilesPaginadosYLimitaSize() throws Exception {
        when(perfilService.listar(any())).thenReturn(new PageImpl<>(List.of(
                new PerfilDTO(1L, "ADMIN", Set.of(new PermisoDTO(2L, "LEER")))),
                PageRequest.of(0, 100), 1));
        mvc.perform(get("/perfiles?size=500").with(con(PermisosPerfil.LEER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id_perfil").value(1))
                .andExpect(jsonPath("$.content[0].permisos[0].id_permiso").value(2))
                .andExpect(jsonPath("$.content[0].permisos[0].nombre").value("LEER"))
                .andExpect(jsonPath("$.page.total_elements").value(1))
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.size").value(100))
                .andExpect(jsonPath("$.page.total_pages").value(1))
                .andExpect(jsonPath("$.page.totalElements").doesNotExist())
                .andExpect(jsonPath("$.totalElements").doesNotExist());
        verify(perfilService).listar(PageRequest.of(0, 100, org.springframework.data.domain.Sort.by("idPerfil")));
    }

    @Test
    void lecturaIndividualYCatalogoPermisosSonJson() throws Exception {
        when(perfilService.obtener(1L)).thenReturn(new PerfilDTO(1L, "ADMIN", Set.of()));
        when(permisoService.listar()).thenReturn(List.of(new PermisoDTO(2L, "LEER")));
        mvc.perform(get("/perfiles/1").with(con(PermisosPerfil.LEER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id_perfil").value(1))
                .andExpect(jsonPath("$.nombre").value("ADMIN"));
        mvc.perform(get("/permisos").with(con(PermisosPerfil.PERMISO_LEER)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id_permiso").value(2));
    }

    @Test
    void creaActualizaYEliminaConRespuestasJson() throws Exception {
        PerfilDTO dto = new PerfilDTO(1L, "ADMIN", Set.of());
        when(perfilService.crear(any())).thenReturn(dto);
        when(perfilService.actualizar(eq(1L), any())).thenReturn(dto);
        mvc.perform(post("/perfiles").with(con(PermisosPerfil.CREAR))
                        .contentType("application/json").content("{\"nombre\":\"ADMIN\",\"permisos\":[]}"))
                .andExpect(status().isCreated()).andExpect(header().doesNotExist("Location"))
                .andExpect(jsonPath("$.id_perfil").value(1));
        mvc.perform(put("/perfiles/1").with(con(PermisosPerfil.EDITAR))
                        .contentType("application/json").content("{\"nombre\":\"ADMIN\",\"permisos\":[]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("ADMIN"));
        mvc.perform(delete("/perfiles/1").with(con(PermisosPerfil.ELIMINAR)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.mensaje").value("Perfil eliminado"));
    }

    @Test
    void validaEntradaYErroresDeNegocioEnJson() throws Exception {
        mvc.perform(post("/perfiles").with(con(PermisosPerfil.CREAR))
                        .contentType("application/json").content("{\"nombre\":\" \",\"permisos\":[null]}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").exists());
        verify(perfilService, never()).crear(any());
        doThrow(new PerfilException(org.springframework.http.HttpStatus.CONFLICT, "Perfil asignado a usuarios"))
                .when(perfilService).eliminar(1L);
        mvc.perform(delete("/perfiles/1").with(con(PermisosPerfil.ELIMINAR)))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value("Perfil asignado a usuarios"));
        mvc.perform(post("/perfiles").with(con(PermisosPerfil.CREAR))
                        .contentType("application/json").content("{\"nombre\":"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value("JSON inválido"));
        mvc.perform(get("/perfiles?sort=permisos").with(con(PermisosPerfil.LEER)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Campo de ordenamiento inválido"));
    }

    @Test
    void sinAutoridadNoEjecutaOperaciones() throws Exception {
        mvc.perform(get("/perfiles").with(con(PermisosPerfil.CREAR))).andExpect(status().isForbidden());
        mvc.perform(get("/perfiles/1").with(con(PermisosPerfil.CREAR))).andExpect(status().isForbidden());
        mvc.perform(get("/permisos").with(con(PermisosPerfil.LEER))).andExpect(status().isForbidden());
        mvc.perform(post("/perfiles").with(con(PermisosPerfil.LEER))
                .contentType("application/json").content("{\"nombre\":\"ADMIN\",\"permisos\":[]}"))
                .andExpect(status().isForbidden());
        mvc.perform(put("/perfiles/1").with(con(PermisosPerfil.LEER))
                .contentType("application/json").content("{\"nombre\":\"ADMIN\",\"permisos\":[]}"))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/perfiles/1").with(con(PermisosPerfil.LEER)))
                .andExpect(status().isForbidden());
        mvc.perform(get("/perfiles")).andExpect(status().isForbidden());
        verifyNoInteractions(perfilService, permisoService);
    }
}
