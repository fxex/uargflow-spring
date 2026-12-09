package com.uargflow.modules.usuario;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import com.uargflow.modules.perfil.Perfil;
import com.uargflow.modules.perfil.PerfilRepository;
import com.uargflow.modules.usuario.contratos.UsuarioRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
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
    private final PerfilRepository perfilRepository;

    public UsuarioDTO obtenerPorEmail(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));
        return new UsuarioDTO(usuario.getIdUsuario(), usuario.getNombre(), usuario.getEmail());
    }

    @Transactional(readOnly = true)
    public UsuarioSeguridadDTO obtenerUsuarioPorIdUsuario(Long idUsuario){
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new UsuarioException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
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
        if (!ids.isEmpty()) {
            for (Object[] fila : usuarioRepository.obtenerPerfilesDeUsuarios(ids)) {
                Long idUsuario = (Long) fila[0];
                perfilesPorUsuario.computeIfAbsent(idUsuario, id -> new HashSet<>()).add((String) fila[1]);
            }
        }

        return pagina.map(usuario -> new UsuarioTablaDTO(
                usuario.getIdUsuario(), usuario.getNombre(), usuario.getEmail(),
                Set.copyOf(perfilesPorUsuario.getOrDefault(usuario.getIdUsuario(), Set.of()))));
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioTablaDTO obtener(Long id) {
        Usuario usuario = buscar(id);
        return new UsuarioTablaDTO(usuario.getIdUsuario(), usuario.getNombre(), usuario.getEmail(),
                Set.copyOf(usuarioRepository.obtenerPerfiles(id)));
    }

    @Override
    @Transactional
    public UsuarioTablaDTO crear(UsuarioRequest request) {
        String email = normalizarEmail(request.email());
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new UsuarioException(HttpStatus.CONFLICT, "Email ya registrado");
        }
        Set<Perfil> perfiles = buscarPerfiles(request.perfiles());
        String nombre = request.nombre().trim();
        Usuario usuario = usuarioRepository.save(new Usuario(null, email, nombre, perfiles));
        return convertir(usuario);
    }

    @Override
    @Transactional
    public UsuarioTablaDTO actualizar(Long id, UsuarioRequest request) {
        Usuario usuario = buscar(id);
        String email = normalizarEmail(request.email());
        if (usuarioRepository.existsByEmailIgnoreCaseAndIdUsuarioNot(email, id)) {
            throw new UsuarioException(HttpStatus.CONFLICT, "Email ya registrado");
        }
        Set<Perfil> perfiles = buscarPerfiles(request.perfiles());
        usuario.setNombre(request.nombre().trim());
        usuario.setEmail(email);
        usuario.getPerfiles().clear();
        usuario.getPerfiles().addAll(perfiles);
        return convertir(usuario);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Usuario usuario = buscar(id);
        usuario.getPerfiles().clear();
        usuarioRepository.delete(usuario);
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    private Set<Perfil> buscarPerfiles(Set<Long> ids) {
        if (ids.isEmpty()) {
            return new HashSet<>();
        }
        List<Perfil> encontrados = perfilRepository.findAllById(ids);
        if (encontrados.size() != ids.size()) {
            throw new UsuarioException(HttpStatus.BAD_REQUEST, "Uno o más perfiles no existen");
        }
        return new HashSet<>(encontrados);
    }

    private UsuarioTablaDTO convertir(Usuario usuario) {
        Set<String> nombres = new HashSet<>();
        for (Perfil perfil : usuario.getPerfiles()) {
            nombres.add(perfil.getNombre());
        }
        return new UsuarioTablaDTO(usuario.getIdUsuario(), usuario.getNombre(),
                usuario.getEmail(), Set.copyOf(nombres));
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
