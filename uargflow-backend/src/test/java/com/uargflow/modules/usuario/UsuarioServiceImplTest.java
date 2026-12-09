package com.uargflow.modules.usuario;

import com.uargflow.modules.usuario.contratos.UsuarioSeguridadDTO;
import com.uargflow.modules.usuario.contratos.UsuarioTablaDTO;
import com.uargflow.modules.usuario.contratos.UsuarioRequest;
import com.uargflow.modules.perfil.Perfil;
import com.uargflow.modules.perfil.PerfilRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PerfilRepository perfilRepository;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    @Test
    void obtieneNombresDePerfilesYPermisosActuales() {
        Usuario usuario = new Usuario(7L, "ana@example.com", "Ana", Set.of());
        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.obtenerPerfiles(7L)).thenReturn(Set.of("ADMIN", "EDITOR"));
        when(usuarioRepository.obtenerPermisos(7L)).thenReturn(Set.of("LEER", "EDITAR"));

        UsuarioSeguridadDTO resultado = usuarioService.obtenerUsuarioPorIdUsuario(7L);

        assertEquals(Set.of("ADMIN", "EDITOR"), resultado.getPerfiles());
        assertEquals(Set.of("LEER", "EDITAR"), resultado.getPermisos());
    }

    @Test
    void usuarioSinPerfilesNoTienePermisos() {
        Usuario usuario = new Usuario(8L, "bea@example.com", "Bea", Set.of());
        when(usuarioRepository.findById(8L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.obtenerPerfiles(8L)).thenReturn(Set.of());
        when(usuarioRepository.obtenerPermisos(8L)).thenReturn(Set.of());

        UsuarioSeguridadDTO resultado = usuarioService.obtenerUsuarioPorIdUsuario(8L);

        assertEquals(Set.of(), resultado.getPerfiles());
        assertEquals(Set.of(), resultado.getPermisos());
    }

    @Test
    void listaUsuariosPaginadosConNombresDePerfilesSinDuplicarlos() {
        PageRequest pagina = PageRequest.of(1, 2);
        Usuario ana = new Usuario(7L, "ana@example.com", "Ana", Set.of());
        Usuario bea = new Usuario(8L, "bea@example.com", "Bea", Set.of());
        when(usuarioRepository.findAll(pagina)).thenReturn(new PageImpl<>(List.of(ana, bea), pagina, 5));
        when(usuarioRepository.obtenerPerfilesDeUsuarios(Set.of(7L, 8L))).thenReturn(List.of(
                new Object[]{7L, "ADMIN"}, new Object[]{7L, "EDITOR"},
                new Object[]{7L, "ADMIN"}));

        Page<UsuarioTablaDTO> resultado = usuarioService.listarUsuarios(pagina);

        assertEquals(5, resultado.getTotalElements());
        assertEquals(1, resultado.getNumber());
        assertEquals(7L, resultado.getContent().getFirst().idUsuario());
        assertEquals("Ana", resultado.getContent().getFirst().nombre());
        assertEquals("ana@example.com", resultado.getContent().getFirst().email());
        assertEquals(Set.of("ADMIN", "EDITOR"), resultado.getContent().getFirst().perfiles());
        assertEquals(Set.of(), resultado.getContent().get(1).perfiles());
    }

    @Test
    void paginaVaciaNoConsultaPerfiles() {
        PageRequest pagina = PageRequest.of(0, 10);
        when(usuarioRepository.findAll(pagina)).thenReturn(Page.empty(pagina));

        assertEquals(0, usuarioService.listarUsuarios(pagina).getTotalElements());
        verifyNoMoreInteractions(usuarioRepository);
    }

    @Test
    void obtieneUsuarioConNombresDePerfiles() {
        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(
                new Usuario(7L, "ana@example.com", "Ana", Set.of())));
        when(usuarioRepository.obtenerPerfiles(7L)).thenReturn(Set.of("ADMIN"));

        UsuarioTablaDTO usuario = usuarioService.obtener(7L);

        assertEquals(Set.of("ADMIN"), usuario.perfiles());
        assertEquals("ana@example.com", usuario.email());
    }

    @Test
    void devuelve404SiNoExiste() {
        when(usuarioRepository.findById(77L)).thenReturn(Optional.empty());
        assertEquals(404, assertThrows(UsuarioException.class,
                () -> usuarioService.obtener(77L)).getStatus().value());
    }

    @Test
    void creaUsuarioConEmailNormalizadoYPerfilesValidos() {
        Perfil admin = new Perfil(3L, "ADMIN", Set.of());
        when(perfilRepository.findAllById(Set.of(3L))).thenReturn(List.of(admin));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario usuario = invocation.getArgument(0);
            usuario.setIdUsuario(9L);
            return usuario;
        });

        UsuarioTablaDTO creado = usuarioService.crear(
                new UsuarioRequest(" Ana ", "ANA@EXAMPLE.COM", Set.of(3L)));

        assertEquals(9L, creado.idUsuario());
        assertEquals("ana@example.com", creado.email());
        assertEquals("Ana", creado.nombre());
        assertEquals(Set.of("ADMIN"), creado.perfiles());
    }

    @Test
    void rechazaEmailDuplicadoYPerfilesInexistentes() {
        when(usuarioRepository.existsByEmailIgnoreCase("ana@example.com")).thenReturn(true);
        assertEquals(409, assertThrows(UsuarioException.class, () -> usuarioService.crear(
                new UsuarioRequest("Ana", "ANA@example.com", Set.of()))).getStatus().value());
        when(perfilRepository.findAllById(Set.of(3L, 4L)))
                .thenReturn(List.of(new Perfil(3L, "ADMIN", Set.of())));
        assertEquals(400, assertThrows(UsuarioException.class, () -> usuarioService.crear(
                new UsuarioRequest("Bea", "bea@example.com", Set.of(3L, 4L)))).getStatus().value());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void actualizaEmailNombreYReemplazaTodosLosPerfiles() {
        Usuario usuario = new Usuario(7L, "ana@example.com", "Ana",
                new java.util.HashSet<>(Set.of(new Perfil(1L, "VIEJO", Set.of()))));
        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(usuario));
        when(perfilRepository.findAllById(Set.of(3L)))
                .thenReturn(List.of(new Perfil(3L, "ADMIN", Set.of())));

        UsuarioTablaDTO actualizado = usuarioService.actualizar(7L,
                new UsuarioRequest(" Bea ", "BEA@EXAMPLE.COM", Set.of(3L)));

        assertEquals("bea@example.com", usuario.getEmail());
        assertEquals("Bea", usuario.getNombre());
        assertEquals(Set.of("ADMIN"), actualizado.perfiles());
        assertEquals(Set.of(3L), usuario.getPerfiles().stream().map(Perfil::getIdPerfil)
                .collect(java.util.stream.Collectors.toSet()));
    }

    @Test
    void editarConEmailOcupadoDevuelve409() {
        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(
                new Usuario(7L, "ana@example.com", "Ana", new java.util.HashSet<>())));
        when(usuarioRepository.existsByEmailIgnoreCaseAndIdUsuarioNot("bea@example.com", 7L)).thenReturn(true);
        assertEquals(409, assertThrows(UsuarioException.class, () -> usuarioService.actualizar(7L,
                new UsuarioRequest("Bea", "bea@example.com", Set.of()))).getStatus().value());
    }

    @Test
    void eliminaUsuarioYDesvinculaSusPerfiles() {
        Usuario usuario = new Usuario(7L, "ana@example.com", "Ana",
                new java.util.HashSet<>(Set.of(new Perfil(3L, "ADMIN", Set.of()))));
        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(usuario));

        usuarioService.eliminar(7L);

        assertTrue(usuario.getPerfiles().isEmpty());
        verify(usuarioRepository).delete(usuario);
    }

    @Test
    void actualizaConPerfilesVaciosSinConsultarCatalogo() {
        Usuario usuario = new Usuario(7L, "ana@example.com", "Ana",
                new java.util.HashSet<>(Set.of(new Perfil(3L, "ADMIN", Set.of()))));
        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(usuario));

        UsuarioTablaDTO actualizado = usuarioService.actualizar(7L,
                new UsuarioRequest("Ana", "ana@example.com", Set.of()));

        assertTrue(actualizado.perfiles().isEmpty());
        verifyNoInteractions(perfilRepository);
    }

    @Test
    void usuarioEliminadoNoCargaSuPrincipalDeSeguridad() {
        when(usuarioRepository.findById(7L)).thenReturn(Optional.empty());

        assertEquals(404, assertThrows(UsuarioException.class,
                () -> usuarioService.obtenerUsuarioPorIdUsuario(7L)).getStatus().value());
        verify(usuarioRepository, never()).obtenerPermisos(any());
    }
}
