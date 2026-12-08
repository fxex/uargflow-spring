package com.uargflow.modules.perfil;

import com.uargflow.modules.perfil.contratos.PermisoDTO;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/permisos")
@RequiredArgsConstructor
public class PermisoController {
    private final PermisoService permisoService;

    @GetMapping({"", "/"})
    @PreAuthorize("hasAuthority('" + PermisosPerfil.PERMISO_LEER + "')")
    public List<PermisoDTO> listar() {
        return permisoService.listar();
    }
}
