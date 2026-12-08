package com.uargflow.modules.perfil;

import com.uargflow.modules.perfil.contratos.PerfilDTO;
import com.uargflow.modules.perfil.contratos.PerfilRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PerfilService {
    Page<PerfilDTO> listar(Pageable pageable);
    PerfilDTO obtener(Long id);
    PerfilDTO crear(PerfilRequest request);
    PerfilDTO actualizar(Long id, PerfilRequest request);
    void eliminar(Long id);
}
