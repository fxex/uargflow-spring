package com.uargflow.modules.usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "permiso")
@Getter
@Setter
@AllArgsConstructor
@ToString
public class Permiso {
    @Id
    @Column(name = "id_permiso")
    private Long idPermiso;
    
    @Column(name = "nombre")
    private String nombre;
}
