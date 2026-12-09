package com.uargflow.modules.auth;

import com.uargflow.utils.JwtUtil;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JwtRevocadoService {
    private final JwtRevocadoRepository repository;
    private final JwtUtil jwtUtil;
    private final String secret;

    public JwtRevocadoService(JwtRevocadoRepository repository, JwtUtil jwtUtil,
                              @Value("${app.jwt.secret}") String secret) {
        this.repository = repository;
        this.jwtUtil = jwtUtil;
        this.secret = secret;
    }

    @Transactional
    public void revocar(String token) {
        Instant vencimiento = jwtUtil.obtenerVencimiento(token, secret);
        repository.save(new JwtRevocado(hash(token), vencimiento));
    }

    @Transactional(readOnly = true)
    public boolean estaRevocado(String token) {
        return repository.existsById(hash(token));
    }

    @Scheduled(fixedDelay = 3_600_000, initialDelay = 3_600_000)
    @Transactional
    public void limpiarExpirados() {
        repository.eliminarExpirados(Instant.now());
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 no disponible", exception);
        }
    }
}
