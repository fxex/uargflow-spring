package com.uargflow.modules.usuario;

import com.uargflow.modules.usuario.contratos.UsuarioTablaDTO;
import com.uargflow.modules.usuario.contratos.UsuarioRequest;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('" + PermisosUsuario.LEER + "')")
    public UsuarioTablaDTO obtener(@PathVariable Long id) {
        return usuarioService.obtener(id);
    }

    @PostMapping({"", "/"})
    @PreAuthorize("hasAuthority('" + PermisosUsuario.CREAR + "')")
    public ResponseEntity<UsuarioTablaDTO> crear(@Valid @RequestBody UsuarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crear(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + PermisosUsuario.EDITAR + "')")
    public UsuarioTablaDTO actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest request) {
        return usuarioService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('" + PermisosUsuario.ELIMINAR + "')")
    public Map<String, String> eliminar(@PathVariable Long id) {
        usuarioService.eliminar(id);
        return Map.of("mensaje", "Usuario eliminado");
    }
}
