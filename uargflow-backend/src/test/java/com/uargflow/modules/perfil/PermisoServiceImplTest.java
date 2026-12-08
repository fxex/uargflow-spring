package com.uargflow.modules.perfil;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class PermisoServiceImplTest {
    @Test
    void devuelveCatalogoOrdenadoComoDto() {
        PermisoRepository repository = mock(PermisoRepository.class);
        when(repository.findAll(Sort.by("idPermiso")))
                .thenReturn(List.of(new Permiso(1L, "PERFIL_LEER"), new Permiso(2L, "PERMISO_LEER")));

        var resultado = new PermisoServiceImpl(repository).listar();

        assertEquals(2, resultado.size());
        assertEquals("PERFIL_LEER", resultado.getFirst().nombre());
        assertEquals(2L, resultado.get(1).idPermiso());
    }
}
