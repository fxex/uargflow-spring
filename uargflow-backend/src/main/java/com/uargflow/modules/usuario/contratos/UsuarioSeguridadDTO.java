package com.uargflow.modules.usuario.contratos;

import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UsuarioSeguridadDTO {
    private Long idUsuario;
    private String correo;
    private Set<String> perfiles;
    private Set<String> permisos;
}
