package com.uargflow.modules.auth;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.uargflow.modules.usuario.UsuarioService;
import com.uargflow.modules.usuario.contratos.UsuarioDTO;
import com.uargflow.utils.JwtUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Slf4j
public class AuthController {
    @Value("${app.google.client-id}")
    private String googleClientId;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration}")
    private Long jwtExpiration;

    private final UsuarioService usuarioService;

    private final JwtUtil jwtUtil;

    private final JwtRevocadoService jwtRevocadoService;

    @PostMapping("/logout")
    public Map<String, String> logout(@RequestHeader("Authorization") String authorization) {
        jwtRevocadoService.revocar(authorization.substring("Bearer ".length()));
        return Map.of("mensaje", "Sesión cerrada");
    }

    @PostMapping("/google")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String tokenDeReact = body.get("token");

        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(),
                    new GsonFactory())
                    .setAudience(Collections.singletonList(googleClientId))
                    .build();

            // Esto valida criptográficamente que el token viene de Google
            GoogleIdToken idToken = verifier.verify(tokenDeReact);

            if (idToken == null) {
                return ResponseEntity.status(401).body("Token de Google inválido");
            }

            GoogleIdToken.Payload payload = idToken.getPayload();
            String email = payload.getEmail();

            // 1. Buscas o creas el usuario en MySQL
            UsuarioDTO usuario = usuarioService.obtenerPorEmail(email);

            // 2. Generas el token real
            String tokenJwt = jwtUtil.generarToken(usuario, jwtSecret, jwtExpiration);

            // 3. Devuelves los datos reales
            return ResponseEntity.ok(Map.of(
                    "mensaje", "Autenticación exitosa",
                    "email", usuario.getEmail(),
                    "nombre", usuario.getNombre(),
                    "jwt", tokenJwt));

        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error validando el token: " + e.getMessage());
        }
    }
}
