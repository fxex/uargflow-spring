package com.uargflow.modules.auth;

import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JwtRevocadoRepository extends JpaRepository<JwtRevocado, String> {
    @Modifying
    @Query("delete from JwtRevocado token where token.expiraEn <= :ahora")
    void eliminarExpirados(@Param("ahora") Instant ahora);
}
