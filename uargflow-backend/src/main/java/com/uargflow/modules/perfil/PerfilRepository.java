package com.uargflow.modules.perfil;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PerfilRepository extends JpaRepository<Perfil, Long> {
    boolean existsByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCaseAndIdPerfilNot(String nombre, Long idPerfil);

    @Query("""
            select perfil.idPerfil, permiso.idPermiso, permiso.nombre
            from Perfil perfil
            join perfil.permisos permiso
            where perfil.idPerfil in :ids
            """)
    List<Object[]> obtenerPermisosDePerfiles(@Param("ids") Collection<Long> ids);
}
