package com.uargflow.config;

import com.uargflow.modules.usuario.UsuarioService;
import com.uargflow.modules.usuario.UsuarioException;
import org.springframework.http.HttpStatus;
import com.uargflow.modules.usuario.contratos.UsuarioSeguridadDTO;
import com.uargflow.utils.JwtUtil;
import com.uargflow.modules.auth.JwtRevocadoService;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class JwtAuthenticationFilterTest {

    private final JwtUtil jwtUtil = mock(JwtUtil.class);
    private final UsuarioService usuarioService = mock(UsuarioService.class);
    private final JwtRevocadoService revocados = mock(JwtRevocadoService.class);
    private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtUtil, usuarioService, revocados);

    @AfterEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void colocaPerfilesYPermisosEnPrincipalSoloPermisosEnAuthorities() throws Exception {
        ReflectionTestUtils.setField(filter, "jwtSecret", "secret");
        when(jwtUtil.validarToken("token", "secret")).thenReturn(true);
        when(jwtUtil.obtenerIdUsuarioToken("token", "secret")).thenReturn("7");
        when(usuarioService.obtenerUsuarioPorIdUsuario(7L)).thenReturn(
                new UsuarioSeguridadDTO(7L, "ana@example.com", Set.of("ADMIN"), Set.of("LEER")));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token");
        filter.doFilter(request, new MockHttpServletResponse(), mock(FilterChain.class));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UsuarioPrincipal principal = (UsuarioPrincipal) authentication.getPrincipal();
        assertEquals(Set.of("ADMIN"), principal.getPerfiles());
        assertEquals(Set.of("LEER"), principal.getPermisos());
        assertEquals(Set.of("LEER"), authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority()).collect(java.util.stream.Collectors.toSet()));
    }

    @Test
    void tokenInvalidoNoConsultaUsuarioNiAutentica() throws Exception {
        ReflectionTestUtils.setField(filter, "jwtSecret", "secret");
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer invalid");

        filter.doFilter(request, new MockHttpServletResponse(), mock(FilterChain.class));

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(usuarioService);
    }

    @Test
    void consultaPermisosNuevamenteEnCadaPeticion() throws Exception {
        ReflectionTestUtils.setField(filter, "jwtSecret", "secret");
        when(jwtUtil.validarToken("token", "secret")).thenReturn(true);
        when(jwtUtil.obtenerIdUsuarioToken("token", "secret")).thenReturn("7");
        when(usuarioService.obtenerUsuarioPorIdUsuario(7L)).thenReturn(
                new UsuarioSeguridadDTO(7L, "ana@example.com", Set.of("ADMIN"), Set.of("LEER")),
                new UsuarioSeguridadDTO(7L, "ana@example.com", Set.of("EDITOR"), Set.of("EDITAR")));

        MockHttpServletRequest primera = new MockHttpServletRequest();
        primera.addHeader("Authorization", "Bearer token");
        filter.doFilter(primera, new MockHttpServletResponse(), mock(FilterChain.class));
        assertEquals(Set.of("LEER"), ((UsuarioPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal()).getPermisos());

        SecurityContextHolder.clearContext();
        MockHttpServletRequest segunda = new MockHttpServletRequest();
        segunda.addHeader("Authorization", "Bearer token");
        filter.doFilter(segunda, new MockHttpServletResponse(), mock(FilterChain.class));

        Authentication actual = SecurityContextHolder.getContext().getAuthentication();
        assertEquals(Set.of("EDITOR"), ((UsuarioPrincipal) actual.getPrincipal()).getPerfiles());
        assertEquals(Set.of("EDITAR"), ((UsuarioPrincipal) actual.getPrincipal()).getPermisos());
        assertEquals("EDITAR", actual.getAuthorities().iterator().next().getAuthority());
        verify(usuarioService, times(2)).obtenerUsuarioPorIdUsuario(7L);
    }

    @Test
    void usuarioEliminadoNoAutenticaNiRompeLaPeticion() throws Exception {
        ReflectionTestUtils.setField(filter, "jwtSecret", "secret");
        when(jwtUtil.validarToken("token", "secret")).thenReturn(true);
        when(jwtUtil.obtenerIdUsuarioToken("token", "secret")).thenReturn("7");
        when(usuarioService.obtenerUsuarioPorIdUsuario(7L))
                .thenThrow(new UsuarioException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token");
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, new MockHttpServletResponse(), chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(chain).doFilter(any(), any());
    }

    @Test
    void tokenRevocadoResponde401YNoContinuaLaCadena() throws Exception {
        ReflectionTestUtils.setField(filter, "jwtSecret", "secret");
        when(jwtUtil.validarToken("token", "secret")).thenReturn(true);
        when(revocados.estaRevocado("token")).thenReturn(true);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertEquals(401, response.getStatus());
        assertTrue(response.getContentType().contains("application/problem+json"));
        assertTrue(response.getContentAsString().contains("Token revocado"));
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(usuarioService);
        verifyNoInteractions(chain);
    }

    @Test
    void tokenVigenteConsultaRevocacionAntesDeAutenticar() throws Exception {
        ReflectionTestUtils.setField(filter, "jwtSecret", "secret");
        when(jwtUtil.validarToken("token", "secret")).thenReturn(true);
        when(jwtUtil.obtenerIdUsuarioToken("token", "secret")).thenReturn("7");
        when(usuarioService.obtenerUsuarioPorIdUsuario(7L)).thenReturn(
                new UsuarioSeguridadDTO(7L, "ana@example.com", Set.of(), Set.of("LEER")));
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token");

        filter.doFilter(request, new MockHttpServletResponse(), mock(FilterChain.class));

        verify(revocados).estaRevocado("token");
        assertEquals("LEER", SecurityContextHolder.getContext().getAuthentication()
                .getAuthorities().iterator().next().getAuthority());
    }
}
