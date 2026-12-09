package com.uargflow.utils;

import com.uargflow.modules.usuario.contratos.UsuarioDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {
    @Test
    void emiteTokensDistintosYPuedeLeerSuVencimiento() {
        JwtUtil util = new JwtUtil();
        UsuarioDTO usuario = new UsuarioDTO(7L, "Ana", "ana@example.com");
        String secreto = "abcdefghijklmnopqrstuvwxyz1234567890";

        String primero = util.generarToken(usuario, secreto, 60_000L);
        String segundo = util.generarToken(usuario, secreto, 60_000L);

        assertNotEquals(primero, segundo);
        assertTrue(util.validarToken(primero, secreto));
        assertTrue(util.obtenerVencimiento(primero, secreto).isAfter(java.time.Instant.now()));
    }
}
