package com.venta.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.venta.entity.Usuario;
import com.venta.repository.UsuarioRepository;

@Service
public class UsuarioServicelmpl implements UsuarioService{

	@Autowired
	 private UsuarioRepository usuarioRepository;
	
	@Override
	public Usuario login(String usuario, String clave) {
		return usuarioRepository.findByUsuarioAndClave(usuario,clave);
	}

}
