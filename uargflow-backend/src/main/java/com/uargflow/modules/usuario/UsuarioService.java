package com.uargflow.modules.usuario;

import com.uargflow.modules.usuario.contratos.UsuarioDTO;
import com.uargflow.modules.usuario.contratos.UsuarioSeguridadDTO;

public interface UsuarioService {
    public UsuarioDTO obtenerPorEmail(String email);
    public UsuarioSeguridadDTO obtenerUsuarioPorIdUsuario(Long idUsuario);
}
