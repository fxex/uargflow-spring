package com.uargflow.modules.usuario;

import com.uargflow.modules.usuario.contratos.UsuarioDTO;
import com.uargflow.modules.usuario.contratos.UsuarioSeguridadDTO;
import com.uargflow.modules.usuario.contratos.UsuarioTablaDTO;
import com.uargflow.modules.usuario.contratos.UsuarioRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UsuarioService {
    public UsuarioDTO obtenerPorEmail(String email);
    public UsuarioSeguridadDTO obtenerUsuarioPorIdUsuario(Long idUsuario);
    Page<UsuarioTablaDTO> listarUsuarios(Pageable pageable);
    UsuarioTablaDTO obtener(Long id);
    UsuarioTablaDTO crear(UsuarioRequest request);
    UsuarioTablaDTO actualizar(Long id, UsuarioRequest request);
    void eliminar(Long id);
}
