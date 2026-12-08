package com.uargflow.modules.usuario.contratos;

import java.util.Set;

public record UsuarioTablaDTO(Long idUsuario, String nombre, String email, Set<String> perfiles) {
}
