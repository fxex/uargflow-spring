package com.uargflow.modules.usuario;

import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario obtenerPorEmail(String email, String nombre) {
        // Busca si el usuario ya existe. Si no existe, lo crea y lo guarda en la BD.
        return usuarioRepository.findByEmail(email)
                .orElseGet(() -> usuarioRepository.save(new Usuario(email, nombre)));
    }
}
