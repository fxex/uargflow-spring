package com.uargflow.modules.perfil.contratos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record PerfilRequest(
        @NotBlank @Size(max = 255) String nombre,
        @NotNull Set<@NotNull @Positive Long> permisos) {
}
