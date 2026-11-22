package com.uargflow.modules.usuario;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.uargflow.modules.usuario.contratos.UsuarioDTO;
import com.uargflow.modules.usuario.contratos.UsuarioSeguridadDTO;
import com.uargflow.modules.usuario.contratos.UsuarioTablaDTO;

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
        Set<String> perfiles = this.usuarioRepository.obtenerPerfiles(idUsuario);
        Set<String> permisos = this.usuarioRepository.obtenerPermisos(idUsuario);
        return new UsuarioSeguridadDTO(usuario.getIdUsuario(), usuario.getEmail(), perfiles, permisos);

    }

    @Override
    @Transactional(readOnly = true)
    public Page<UsuarioTablaDTO> listarUsuarios(Pageable pageable) {
        Page<Usuario> pagina = usuarioRepository.findAll(pageable);
        Set<Long> ids = pagina.map(Usuario::getIdUsuario).toSet();
        Map<Long, Set<String>> perfilesPorUsuario = new HashMap<>();
        for (Object[] fila : usuarioRepository.obtenerPerfilesDeUsuarios(ids)) {
            Long idUsuario = (Long) fila[0];
            perfilesPorUsuario.computeIfAbsent(idUsuario, id -> new HashSet<>()).add((String) fila[1]);
        }

        return pagina.map(usuario -> new UsuarioTablaDTO(
                usuario.getIdUsuario(), usuario.getNombre(), usuario.getEmail(),
                Set.copyOf(perfilesPorUsuario.getOrDefault(usuario.getIdUsuario(), Set.of()))));
    }
}
