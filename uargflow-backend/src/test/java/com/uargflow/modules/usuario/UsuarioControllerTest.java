package com.uargflow.modules.usuario;

import com.uargflow.modules.usuario.contratos.UsuarioTablaDTO;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

class UsuarioControllerTest {

    @Test
    void delegaLaPaginaAlServicio() {
        UsuarioService servicio = mock(UsuarioService.class);
        UsuarioController controller = new UsuarioController(servicio);
        PageRequest pagina = PageRequest.of(0, 20);
        Page<UsuarioTablaDTO> esperada = new PageImpl<>(List.of(
                new UsuarioTablaDTO(7L, "Ana", "ana@example.com", Set.of("ADMIN"))));
        when(servicio.listarUsuarios(pagina)).thenReturn(esperada);

        assertEquals(esperada.getContent(), controller.listar(pagina).getContent());
        verify(servicio).listarUsuarios(pagina);
    }

    @Test
    void limitaElTamanoMaximoDePagina() {
        UsuarioService servicio = mock(UsuarioService.class);
        UsuarioController controller = new UsuarioController(servicio);
        when(servicio.listarUsuarios(PageRequest.of(2, 100)))
                .thenReturn(Page.empty(PageRequest.of(2, 100)));

        controller.listar(PageRequest.of(2, 500));

        verify(servicio).listarUsuarios(PageRequest.of(2, 100));
    }

    @Test
    void controlaLaAutoridadEnElEndpoint() throws NoSuchMethodException {
        PreAuthorize autorizacion = UsuarioController.class.getMethod("listar", Pageable.class)
                .getAnnotation(PreAuthorize.class);

        assertNotNull(autorizacion);
        assertEquals("hasAuthority('USUARIO_LEER')", autorizacion.value());
    }
}
