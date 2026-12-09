package com.uargflow.modules.auth;

import com.uargflow.utils.JwtUtil;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtRevocadoServiceTest {
    @Test
    void guardaSoloHashYVencimientoDelToken() throws Exception {
        JwtRevocadoRepository repository = mock(JwtRevocadoRepository.class);
        JwtUtil jwtUtil = mock(JwtUtil.class);
        Instant vencimiento = Instant.parse("2030-01-01T00:00:00Z");
        when(jwtUtil.obtenerVencimiento("token", "secret")).thenReturn(vencimiento);
        JwtRevocadoService service = new JwtRevocadoService(repository, jwtUtil, "secret");

        service.revocar("token");

        ArgumentCaptor<JwtRevocado> captor = ArgumentCaptor.forClass(JwtRevocado.class);
        verify(repository).save(captor.capture());
        String hashEsperado = HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest("token".getBytes(StandardCharsets.UTF_8)));
        assertEquals(hashEsperado, captor.getValue().getTokenHash());
        assertEquals(vencimiento, captor.getValue().getExpiraEn());
        assertFalse(captor.getValue().getTokenHash().contains("token"));
    }

    @Test
    void buscaRevocacionPorHashYPurgaVencidos() {
        JwtRevocadoRepository repository = mock(JwtRevocadoRepository.class);
        JwtRevocadoService service = new JwtRevocadoService(repository, mock(JwtUtil.class), "secret");

        service.estaRevocado("token");
        service.limpiarExpirados();

        verify(repository).existsById(argThat(hash -> hash.length() == 64 && !hash.contains("token")));
        verify(repository).eliminarExpirados(any(Instant.class));
    }
}
