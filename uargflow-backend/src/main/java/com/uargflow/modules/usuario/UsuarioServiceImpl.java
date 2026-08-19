package com.uargflow.modules.usuario;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.uargflow.modules.usuario.contratos.UsuarioDTO;
import com.uargflow.modules.usuario.contratos.UsuarioSeguridadDTO;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDTO obtenerPorEmail(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));
        return new UsuarioDTO(usuario.getIdUsuario(), usuario.getNombre(), usuario.getEmail());
    }

    @Transactional(readOnly = true)
    public UsuarioSeguridadDTO obtenerUsuarioPorIdUsuario(Long idUsuario){
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));
        Set<String> permisos = this.usuarioRepository.obtenerPermisos(idUsuario);
        return new UsuarioSeguridadDTO(usuario.getIdUsuario(), usuario.getEmail(), permisos);

    }
}
