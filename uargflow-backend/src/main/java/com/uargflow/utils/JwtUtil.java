package com.uargflow.utils;

import com.uargflow.modules.usuario.Usuario;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    public String generarToken(Usuario usuario, String secret, long expirationMillis) {
        // Convierte tu texto secreto del .env en una clave criptográfica real
        Key key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

        Date ahora = new Date();
        Date fechaExpiracion = new Date(ahora.getTime() + expirationMillis);

        return Jwts.builder()
                .setSubject(usuario.getEmail()) // El "dueño" del token es el email
                .claim("nombre", usuario.getNombre()) // Puedes guardar info extra aquí
                .setIssuedAt(ahora) // Fecha de creación
                .setExpiration(fechaExpiracion) // Fecha de vencimiento
                .signWith(key, SignatureAlgorithm.HS256) // Firma de seguridad
                .compact(); // Construye el token final (String)
    }
}