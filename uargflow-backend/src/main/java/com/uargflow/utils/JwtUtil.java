package com.uargflow.utils;

import com.uargflow.modules.usuario.contratos.UsuarioDTO;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtUtil {

    public String generarToken(UsuarioDTO usuario, String secret, Long expirationMillis) {
        // Convierte tu texto secreto del .env en una clave criptográfica real
        Key key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

        Date ahora = new Date();
        Date fechaExpiracion = new Date(ahora.getTime() + expirationMillis);

        return Jwts.builder()
                .setSubject(usuario.getIdUsuario().toString()) // El "dueño" del token es el email
                .setId(UUID.randomUUID().toString())
                .claim("correo", usuario.getEmail()) // Puedes guardar info extra aquí
                .setIssuedAt(ahora) // Fecha de creación
                .setExpiration(fechaExpiracion) // Fecha de vencimiento
                .signWith(key, SignatureAlgorithm.HS256) // Firma de seguridad
                .compact(); // Construye el token final (String)
    }

    // Extrae el email (subject) guardado en el token
    public String obtenerIdUsuarioToken(String token, String secret) {
        Key key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public Instant obtenerVencimiento(String token, String secret) {
        Key key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getExpiration()
                .toInstant();
    }

    // Valida que el token esté bien firmado y no haya expirado
    public boolean validarToken(String token, String secret) {
        try {
            Key key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
