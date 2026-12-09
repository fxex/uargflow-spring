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
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = UsuarioController.class, properties = "LOG_LEVEL=INFO")
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, UsuarioExceptionHandler.class})
class UsuarioCrudEndpointTest {
    @Autowired MockMvc mvc;
    @MockitoBean UsuarioService usuarioService;
    @MockitoBean JwtUtil jwtUtil;
    @MockitoBean JwtRevocadoService jwtRevocadoService;

    private static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.UserRequestPostProcessor con(String permiso) {
        return user("ana").authorities(new SimpleGrantedAuthority(permiso));
    }

    @Test
    void consultaPorIdYDevuelveJsonSnakeCase() throws Exception {
        when(usuarioService.obtener(7L)).thenReturn(new UsuarioTablaDTO(
                7L, "Ana", "ana@example.com", Set.of("ADMIN")));
        mvc.perform(get("/usuarios/7").with(con(PermisosUsuario.LEER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id_usuario").value(7))
                .andExpect(jsonPath("$.perfiles[0]").value("ADMIN"));
    }

    @Test
    void creaEditaYEliminaUsuario() throws Exception {
        var dto = new UsuarioTablaDTO(7L, "Ana", "ana@example.com", Set.of("ADMIN"));
        when(usuarioService.crear(any())).thenReturn(dto);
        when(usuarioService.actualizar(eq(7L), any())).thenReturn(dto);
        String solicitud = "{\"nombre\":\"Ana\",\"email\":\"ana@example.com\",\"perfiles\":[3]}";
        mvc.perform(post("/usuarios").with(con(PermisosUsuario.CREAR))
                        .contentType("application/json").content(solicitud))
                .andExpect(status().isCreated())
                .andExpect(header().doesNotExist("Location"))
                .andExpect(jsonPath("$.id_usuario").value(7));
        mvc.perform(put("/usuarios/7").with(con(PermisosUsuario.EDITAR))
                        .contentType("application/json").content(solicitud))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ana@example.com"));
        mvc.perform(delete("/usuarios/7").with(con(PermisosUsuario.ELIMINAR)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Usuario eliminado"));
    }

    @Test
    void validaDatosYReportaErroresJson() throws Exception {
        mvc.perform(post("/usuarios").with(con(PermisosUsuario.CREAR))
                        .contentType("application/json")
                        .content("{\"nombre\":\"\",\"email\":\"incorrecto\",\"perfiles\":[-1]}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").exists());
        mvc.perform(post("/usuarios").with(con(PermisosUsuario.CREAR))
                        .contentType("application/json")
                        .content("{\"nombre\":\"Ana\",\"email\":\"ana@example.com\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").exists());
        verify(usuarioService, never()).crear(any());
        when(usuarioService.obtener(77L)).thenThrow(new UsuarioException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        mvc.perform(get("/usuarios/77").with(con(PermisosUsuario.LEER)))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.detail").value("Usuario no encontrado"));
        when(usuarioService.crear(any())).thenThrow(new UsuarioException(HttpStatus.CONFLICT, "Email ya registrado"));
        mvc.perform(post("/usuarios").with(con(PermisosUsuario.CREAR))
                        .contentType("application/json")
                        .content("{\"nombre\":\"Ana\",\"email\":\"ana@example.com\",\"perfiles\":[]}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value("Email ya registrado"));
    }

    @Test
    void cadaOperacionRequiereSuAutoridad() throws Exception {
        mvc.perform(get("/usuarios/7").with(con(PermisosUsuario.CREAR))).andExpect(status().isForbidden());
        mvc.perform(post("/usuarios").with(con(PermisosUsuario.LEER))
                        .contentType("application/json")
                        .content("{\"nombre\":\"Ana\",\"email\":\"ana@example.com\",\"perfiles\":[]}"))
                .andExpect(status().isForbidden());
        mvc.perform(put("/usuarios/7").with(con(PermisosUsuario.LEER))
                        .contentType("application/json")
                        .content("{\"nombre\":\"Ana\",\"email\":\"ana@example.com\",\"perfiles\":[]}"))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/usuarios/7").with(con(PermisosUsuario.LEER))).andExpect(status().isForbidden());
        verifyNoInteractions(usuarioService);
    }

    @Test
    void jwtDeUsuarioEliminadoNoProduceErrorDeServidor() throws Exception {
        when(jwtUtil.validarToken(eq("token"), anyString())).thenReturn(true);
        when(jwtUtil.obtenerIdUsuarioToken(eq("token"), anyString())).thenReturn("7");
        when(usuarioService.obtenerUsuarioPorIdUsuario(7L))
                .thenThrow(new UsuarioException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        mvc.perform(get("/usuarios/7").header("Authorization", "Bearer token"))
                .andExpect(status().isForbidden());
        verify(usuarioService, never()).obtener(any());
    }
}
