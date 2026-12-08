package com.uargflow.modules.perfil;

import com.uargflow.modules.perfil.contratos.PermisoDTO;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PermisoServiceImpl implements PermisoService {
    private final PermisoRepository permisoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<PermisoDTO> listar() {
        return permisoRepository.findAll(Sort.by("idPermiso")).stream()
                .map(permiso -> new PermisoDTO(permiso.getIdPermiso(), permiso.getNombre()))
                .toList();
    }
}
