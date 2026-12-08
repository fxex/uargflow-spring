package com.uargflow.modules.perfil;

import com.uargflow.modules.perfil.contratos.PerfilDTO;
import com.uargflow.modules.perfil.contratos.PerfilRequest;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PerfilServiceImplTest {
    @Mock PerfilRepository perfilRepository;
    @Mock PermisoRepository permisoRepository;
    @Mock com.uargflow.modules.usuario.UsuarioRepository usuarioRepository;
    @InjectMocks PerfilServiceImpl service;

    @Test
    void creaPerfilConPermisosExistentesYIdGenerado() {
        Permiso leer = new Permiso(1L, "PERFIL_LEER");
        when(perfilRepository.existsByNombreIgnoreCase("ADMIN")).thenReturn(false);
        when(permisoRepository.findAllById(Set.of(1L))).thenReturn(List.of(leer));
        when(perfilRepository.save(any(Perfil.class))).thenAnswer(invocation -> {
            Perfil perfil = invocation.getArgument(0);
            perfil.setIdPerfil(9L);
            return perfil;
        });

        PerfilDTO resultado = service.crear(new PerfilRequest("ADMIN", Set.of(1L)));

        assertEquals(9L, resultado.idPerfil());
        assertEquals("ADMIN", resultado.nombre());
        assertEquals(Set.of(new com.uargflow.modules.perfil.contratos.PermisoDTO(1L, "PERFIL_LEER")),
                resultado.permisos());
    }

    @Test
    void rechazaPermisosInexistentesSinGuardar() {
        when(permisoRepository.findAllById(Set.of(1L, 2L)))
                .thenReturn(List.of(new Permiso(1L, "LEER")));
        assertEquals(400, assertThrows(PerfilException.class,
                () -> service.crear(new PerfilRequest("ADMIN", Set.of(1L, 2L)))).getStatus().value());
        verify(perfilRepository, never()).save(any());
    }

    @Test
    void evitaNombresDuplicadosAlCrearYEditar() {
        when(perfilRepository.existsByNombreIgnoreCase("ADMIN")).thenReturn(true);
        assertEquals(409, assertThrows(PerfilException.class,
                () -> service.crear(new PerfilRequest("ADMIN", Set.of()))).getStatus().value());
        Perfil perfil = new Perfil(3L, "EDITOR", Set.of());
        when(perfilRepository.findById(3L)).thenReturn(Optional.of(perfil));
        when(perfilRepository.existsByNombreIgnoreCaseAndIdPerfilNot("ADMIN", 3L)).thenReturn(true);
        assertEquals(409, assertThrows(PerfilException.class,
                () -> service.actualizar(3L, new PerfilRequest("ADMIN", Set.of()))).getStatus().value());
    }

    @Test
    void actualizaNombreYPermisosComoReemplazoCompleto() {
        Perfil perfil = new Perfil(3L, "EDITOR", new java.util.HashSet<>(Set.of(new Permiso(5L, "VIEJO"))));
        when(perfilRepository.findById(3L)).thenReturn(Optional.of(perfil));
        when(permisoRepository.findAllById(Set.of(1L))).thenReturn(List.of(new Permiso(1L, "NUEVO")));

        PerfilDTO resultado = service.actualizar(3L, new PerfilRequest("ADMIN", Set.of(1L)));

        assertEquals("ADMIN", resultado.nombre());
        assertEquals(Set.of(1L), resultado.permisos().stream().map(p -> p.idPermiso()).collect(java.util.stream.Collectors.toSet()));
    }

    @Test
    void listaPaginaConPermisosEnUnaConsultaYNoConsultaSiEstaVacia() {
        PageRequest pageable = PageRequest.of(0, 2);
        Perfil admin = new Perfil(1L, "ADMIN", Set.of());
        Perfil editor = new Perfil(2L, "EDITOR", Set.of());
        when(perfilRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(admin, editor), pageable, 5));
        when(perfilRepository.obtenerPermisosDePerfiles(Set.of(1L, 2L)))
                .thenReturn(List.<Object[]>of(new Object[]{1L, 3L, "LEER"}));

        Page<PerfilDTO> pagina = service.listar(pageable);

        assertEquals(5, pagina.getTotalElements());
        assertEquals(1, pagina.getContent().getFirst().permisos().size());
        assertTrue(pagina.getContent().get(1).permisos().isEmpty());
        when(perfilRepository.findAll(PageRequest.of(1, 2))).thenReturn(Page.empty(PageRequest.of(1, 2)));
        assertTrue(service.listar(PageRequest.of(1, 2)).isEmpty());
        verify(perfilRepository, times(1)).obtenerPermisosDePerfiles(any());
    }

    @Test
    void impideBorrarPerfilAsignadoYPermiteBorrarUnoLibre() {
        Perfil perfil = new Perfil(3L, "EDITOR", new java.util.HashSet<>(Set.of(new Permiso(1L, "LEER"))));
        when(perfilRepository.findById(3L)).thenReturn(Optional.of(perfil));
        when(usuarioRepository.existsByPerfiles_IdPerfil(3L)).thenReturn(true, false);
        assertEquals(409, assertThrows(PerfilException.class, () -> service.eliminar(3L)).getStatus().value());
        verify(perfilRepository, never()).delete(any());

        service.eliminar(3L);
        assertTrue(perfil.getPermisos().isEmpty());
        verify(perfilRepository).delete(perfil);
    }

    @Test
    void obtenerInexistenteDevuelve404() {
        when(perfilRepository.findById(77L)).thenReturn(Optional.empty());
        assertEquals(404, assertThrows(PerfilException.class, () -> service.obtener(77L)).getStatus().value());
    }

    @Test
    void obtienePerfilConPermisosSinSerializarEntidad() {
        when(perfilRepository.findById(3L)).thenReturn(Optional.of(new Perfil(3L, "EDITOR", Set.of())));
        when(perfilRepository.obtenerPermisosDePerfiles(Set.of(3L)))
                .thenReturn(List.<Object[]>of(new Object[]{3L, 2L, "PERFIL_LEER"}));

        PerfilDTO resultado = service.obtener(3L);

        assertEquals("EDITOR", resultado.nombre());
        assertEquals(Set.of(new com.uargflow.modules.perfil.contratos.PermisoDTO(2L, "PERFIL_LEER")),
                resultado.permisos());
    }
}
