package com.uargflow.modules.perfil;

import com.uargflow.modules.perfil.contratos.PerfilDTO;
import com.uargflow.modules.perfil.contratos.PerfilRequest;
import com.uargflow.modules.perfil.contratos.PermisoDTO;
import com.uargflow.modules.usuario.UsuarioRepository;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PerfilServiceImpl implements PerfilService {
    private final PerfilRepository perfilRepository;
    private final PermisoRepository permisoRepository;
    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<PerfilDTO> listar(Pageable pageable) {
        Page<Perfil> pagina = perfilRepository.findAll(pageable);
        Set<Long> ids = pagina.map(Perfil::getIdPerfil).toSet();
        Map<Long, Set<PermisoDTO>> permisos = permisosPorPerfil(ids);
        return pagina.map(perfil -> convertir(perfil, permisos.getOrDefault(perfil.getIdPerfil(), Set.of())));
    }

    @Override
    @Transactional(readOnly = true)
    public PerfilDTO obtener(Long id) {
        Perfil perfil = buscar(id);
        Map<Long, Set<PermisoDTO>> permisos = permisosPorPerfil(Set.of(id));
        return convertir(perfil, permisos.getOrDefault(id, Set.of()));
    }

    @Override
    @Transactional
    public PerfilDTO crear(PerfilRequest request) {
        String nombre = request.nombre().trim();
        if (perfilRepository.existsByNombreIgnoreCase(nombre)) {
            throw new PerfilException(HttpStatus.CONFLICT, "Ya existe un perfil con ese nombre");
        }
        Set<Permiso> permisos = buscarPermisos(request.permisos());
        Perfil perfil = perfilRepository.save(new Perfil(null, nombre, permisos));
        return convertir(perfil, convertirPermisos(permisos));
    }

    @Override
    @Transactional
    public PerfilDTO actualizar(Long id, PerfilRequest request) {
        Perfil perfil = buscar(id);
        String nombre = request.nombre().trim();
        if (perfilRepository.existsByNombreIgnoreCaseAndIdPerfilNot(nombre, id)) {
            throw new PerfilException(HttpStatus.CONFLICT, "Ya existe un perfil con ese nombre");
        }
        Set<Permiso> permisos = buscarPermisos(request.permisos());
        perfil.setNombre(nombre);
        perfil.getPermisos().clear();
        perfil.getPermisos().addAll(permisos);
        return convertir(perfil, convertirPermisos(permisos));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Perfil perfil = buscar(id);
        if (usuarioRepository.existsByPerfiles_IdPerfil(id)) {
            throw new PerfilException(HttpStatus.CONFLICT, "Perfil asignado a usuarios");
        }
        perfil.getPermisos().clear();
        perfilRepository.delete(perfil);
    }

    private Perfil buscar(Long id) {
        return perfilRepository.findById(id)
                .orElseThrow(() -> new PerfilException(HttpStatus.NOT_FOUND, "Perfil no encontrado"));
    }

    private Set<Permiso> buscarPermisos(Set<Long> ids) {
        if (ids.isEmpty()) {
            return new HashSet<>();
        }
        List<Permiso> encontrados = permisoRepository.findAllById(ids);
        if (encontrados.size() != ids.size()) {
            throw new PerfilException(HttpStatus.BAD_REQUEST, "Uno o más permisos no existen");
        }
        return new HashSet<>(encontrados);
    }

    private Map<Long, Set<PermisoDTO>> permisosPorPerfil(Set<Long> ids) {
        Map<Long, Set<PermisoDTO>> permisos = new HashMap<>();
        if (ids.isEmpty()) {
            return permisos;
        }
        for (Object[] fila : perfilRepository.obtenerPermisosDePerfiles(ids)) {
            Long idPerfil = (Long) fila[0];
            permisos.computeIfAbsent(idPerfil, ignored -> new HashSet<>())
                    .add(new PermisoDTO((Long) fila[1], (String) fila[2]));
        }
        return permisos;
    }

    private Set<PermisoDTO> convertirPermisos(Set<Permiso> permisos) {
        Set<PermisoDTO> resultado = new HashSet<>();
        for (Permiso permiso : permisos) {
            resultado.add(new PermisoDTO(permiso.getIdPermiso(), permiso.getNombre()));
        }
        return Set.copyOf(resultado);
    }

    private PerfilDTO convertir(Perfil perfil, Set<PermisoDTO> permisos) {
        return new PerfilDTO(perfil.getIdPerfil(), perfil.getNombre(), Set.copyOf(permisos));
    }
}
