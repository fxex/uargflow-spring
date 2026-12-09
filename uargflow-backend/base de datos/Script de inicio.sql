create database if not exists uargflow;

create table if not exists permiso(
	id_permiso int auto_increment primary key,
	nombre varchar(255) not NULL 
);

create table if not exists perfil(
	id_perfil int auto_increment primary key,
	nombre varchar(255) not null
);

create table if not exists perfil_permiso(
	id_perfil int not null,
	id_permiso int not null,
	primary key (id_perfil, id_permiso),
	constraint fk_perfil foreign key (id_perfil) references perfil(id_perfil),
	constraint fk_permiso foreign key (id_permiso) references permiso(id_permiso)
);

create table if not EXISTS usuario(
	id_usuario bigint auto_increment primary key,
	nombre varchar(255) not null,
	email varchar(255) not null unique
);

create table if not exists usuario_perfil(
	id_usuario bigint not null,
	id_perfil int not null,
	primary key (id_usuario, id_perfil),
	constraint fk_perfil_usuario foreign key (id_perfil) references perfil(id_perfil),
	constraint fk_usuario foreign key (id_usuario) references usuario(id_usuario)
);

create table if not exists jwt_revocado(
	token_hash char(64) primary key,
	expira_en datetime(6) not null,
	index idx_jwt_revocado_expira_en (expira_en)
);

-- Autoridades para administrar perfiles y consultar el catálogo de permisos.
-- Asignarlas a los perfiles administradores mediante perfil_permiso según corresponda.
insert into permiso (nombre)
select 'PERFIL_LEER' where not exists (select 1 from permiso where nombre = 'PERFIL_LEER');
insert into permiso (nombre)
select 'PERFIL_CREAR' where not exists (select 1 from permiso where nombre = 'PERFIL_CREAR');
insert into permiso (nombre)
select 'PERFIL_EDITAR' where not exists (select 1 from permiso where nombre = 'PERFIL_EDITAR');
insert into permiso (nombre)
select 'PERFIL_ELIMINAR' where not exists (select 1 from permiso where nombre = 'PERFIL_ELIMINAR');
insert into permiso (nombre)
select 'PERMISO_LEER' where not exists (select 1 from permiso where nombre = 'PERMISO_LEER');

-- Autoridades para administrar usuarios; asignarlas al perfil administrador.
insert into permiso (nombre)
select 'USUARIO_LEER' where not exists (select 1 from permiso where nombre = 'USUARIO_LEER');
insert into permiso (nombre)
select 'USUARIO_CREAR' where not exists (select 1 from permiso where nombre = 'USUARIO_CREAR');
insert into permiso (nombre)
select 'USUARIO_EDITAR' where not exists (select 1 from permiso where nombre = 'USUARIO_EDITAR');
insert into permiso (nombre)
select 'USUARIO_ELIMINAR' where not exists (select 1 from permiso where nombre = 'USUARIO_ELIMINAR');

