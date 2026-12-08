package com.uargflow.modules.perfil.contratos;

import java.util.Set;

public record PerfilDTO(Long idPerfil, String nombre, Set<PermisoDTO> permisos) {
}
