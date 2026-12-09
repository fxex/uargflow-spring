package com.uargflow.modules.usuario.contratos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record UsuarioRequest(
        @NotBlank @Size(max = 255) String nombre,
        @NotBlank @Email @Size(max = 255) String email,
        @NotNull Set<@NotNull @Positive Long> perfiles) {
}
