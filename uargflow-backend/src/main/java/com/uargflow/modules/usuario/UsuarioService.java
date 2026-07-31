package com.uargflow.modules.usuario;

import com.uargflow.modules.usuario.contratos.UsuarioDTO;

public interface UsuarioService {
    public UsuarioDTO obtenerPorEmail(String email);
}
