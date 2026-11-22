package com.uargflow.config;

import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UsuarioPrincipal {
    private Long idUsuario;
    private String correo;
    private Set<String> perfiles;
    private Set<String> permisos;
}
