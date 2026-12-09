package com.uargflow.modules.usuario;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndIdUsuarioNot(String email, Long idUsuario);
    boolean existsByPerfiles_IdPerfil(Long idPerfil);

    @Query("""
            select distinct perfil.nombre
            from Usuario u
            join u.perfiles perfil
            where u.idUsuario = :idUsuario
            """)
    Set<String> obtenerPerfiles(@Param("idUsuario") Long idUsuario);

    @Query("""
            select u.idUsuario, perfil.nombre
            from Usuario u
            join u.perfiles perfil
            where u.idUsuario in :ids
            """)
    List<Object[]> obtenerPerfilesDeUsuarios(@Param("ids") Collection<Long> ids);

    @Query("""
            select distinct permiso.nombre
            from Usuario u
            join u.perfiles perfil
            join perfil.permisos permiso
            where u.idUsuario = :idUsuario
            """)
    Set<String> obtenerPermisos(@Param("idUsuario") Long idUsuario);
}
