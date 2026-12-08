package com.uargflow.modules.usuario;

import com.uargflow.modules.usuario.contratos.UsuarioTablaDTO;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/usuarios")
@AllArgsConstructor
public class UsuarioController {
    private final UsuarioService usuarioService;

    @GetMapping({"", "/"})
    @PreAuthorize("hasAuthority('" + PermisosUsuario.LEER + "')")
    public PagedModel<UsuarioTablaDTO> listar(@PageableDefault(size = 20, sort = "idUsuario") Pageable pageable) {
        Pageable paginaLimitada = PageRequest.of(pageable.getPageNumber(),
                Math.min(pageable.getPageSize(), 100), pageable.getSort());
        return new PagedModel<>(usuarioService.listarUsuarios(paginaLimitada));
    }
}
