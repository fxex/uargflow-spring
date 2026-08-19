package com.uargflow.config;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UsuarioPrincipal {
    private Long idUsuario;
    private String correo;
}
