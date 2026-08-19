package com.uargflow.modules.usuario;

import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);

    @Query("""
            select distinc permiso.nombre 
            from Usuario u
            join u.perfiles perfiles
            join perfiles.permisos permisos
            where u.idUsuario = :idUsuario
            """)
    Set<String> obtenerPermisos(@Param("idUsuario") Long idUsuario);
}