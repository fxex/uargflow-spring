package com.uargflow.modules.perfil;

import com.uargflow.modules.perfil.contratos.PerfilDTO;
import com.uargflow.modules.perfil.contratos.PerfilRequest;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/perfiles")
@RequiredArgsConstructor
public class PerfilController {
    private final PerfilService perfilService;

    @GetMapping({ "", "/" })
    @PreAuthorize("hasAuthority('" + PermisosPerfil.LEER + "')")
    public PagedModel<PerfilDTO> listar(@PageableDefault(size = 20, sort = "idPerfil") Pageable pageable) {
        pageable.getSort().forEach(orden -> {
            if (!orden.getProperty().equals("idPerfil") && !orden.getProperty().equals("nombre")) {
                throw new PerfilException(HttpStatus.BAD_REQUEST, "Campo de ordenamiento inválido");
            }
        });
        Pageable paginaLimitada = PageRequest.of(pageable.getPageNumber(),
                Math.min(pageable.getPageSize(), 100), pageable.getSort());
        return new PagedModel<>(perfilService.listar(paginaLimitada));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('" + PermisosPerfil.LEER + "')")
    public PerfilDTO obtener(@PathVariable Long id) {
        return perfilService.obtener(id);
    }

    @PostMapping({ "", "/" })
    @PreAuthorize("hasAuthority('" + PermisosPerfil.CREAR + "')")
    public ResponseEntity<PerfilDTO> crear(@Valid @RequestBody PerfilRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(perfilService.crear(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + PermisosPerfil.EDITAR + "')")
    public PerfilDTO actualizar(@PathVariable Long id, @Valid @RequestBody PerfilRequest request) {
        return perfilService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('" + PermisosPerfil.ELIMINAR + "')")
    public Map<String, String> eliminar(@PathVariable Long id) {
        perfilService.eliminar(id);
        return Map.of("mensaje", "Perfil eliminado");
    }
}
