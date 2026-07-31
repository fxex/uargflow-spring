package com.uargflow.modules.usuario;

import org.springframework.stereotype.Service;

import com.uargflow.modules.usuario.contratos.UsuarioDTO;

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
}
