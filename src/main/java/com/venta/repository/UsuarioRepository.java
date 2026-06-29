package com.venta.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.venta.entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer>{

	 Usuario findByUsuarioAndClave(String usuario,String password);
	
}
