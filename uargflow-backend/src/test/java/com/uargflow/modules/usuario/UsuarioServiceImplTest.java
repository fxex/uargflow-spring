package com.uargflow.modules.usuario;

import com.uargflow.modules.usuario.contratos.UsuarioSeguridadDTO;
import com.uargflow.modules.usuario.contratos.UsuarioTablaDTO;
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
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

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
}
