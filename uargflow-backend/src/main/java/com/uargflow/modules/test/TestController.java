package com.uargflow.modules.test;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = "http://localhost:5173") // Para que React pueda llamarlo
// REVIEW - Eliminar cuando ya no sea necesario para probar la autentificación.
public class TestController {

    // Método PÚBLICO
    @GetMapping("/publico")
    public String endpointPublico() {
        return "¡Hola! Este mensaje es PÚBLICO. Cualquiera puede entrar aquí sin iniciar sesión.";
    }

    // Método PRIVADO
    @GetMapping("/privado")
    public String endpointPrivado() {
        return "¡ÉXITO! Este mensaje es PRIVADO. Si estás leyendo esto, significa que tu token JWT es 100% válido.";
    }
}