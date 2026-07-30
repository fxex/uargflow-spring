package com.uargflow.modules.auth;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.uargflow.modules.usuario.Usuario;
import com.uargflow.modules.usuario.UsuarioService;
import com.uargflow.utils.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    @Value("${app.google.client-id}")
    private String googleClientId;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration}")
    private long jwtExpiration;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/google")
    public ResponseEntity<?> loginConGoogle(@RequestBody Map<String, String> body) {
        String tokenDeReact = body.get("token");

        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(),
                    new GsonFactory())
                    .setAudience(Collections.singletonList(googleClientId))
                    .build();

            // Esto valida criptográficamente que el token viene de Google
            GoogleIdToken idToken = verifier.verify(tokenDeReact);

            if (idToken != null) {
                GoogleIdToken.Payload payload = idToken.getPayload();
                String email = payload.getEmail();
                String nombre = (String) payload.get("name");

                // 1. Buscas o creas el usuario en MySQL
                Usuario usuario = usuarioService.obtenerPorEmail(email, nombre);

                // 2. Generas el token real
                String tokenJwt = jwtUtil.generarToken(usuario, jwtSecret, jwtExpiration);

                // 3. Devuelves los datos reales a React
                return ResponseEntity.ok(Map.of(
                        "mensaje", "Autenticación exitosa",
                        "email", email,
                        "nombre", nombre,
                        "jwt", tokenJwt));
            } else {
                return ResponseEntity.status(401).body("Token de Google inválido");
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error validando el token: " + e.getMessage());
        }
    }
}
