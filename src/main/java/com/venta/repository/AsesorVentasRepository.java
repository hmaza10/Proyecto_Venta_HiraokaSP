package com.venta.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.venta.entity.AsesorVentas;
import com.venta.entity.Usuario;

public interface AsesorVentasRepository extends JpaRepository<AsesorVentas, Integer>{

	AsesorVentas findByUsuario(Usuario usuario);
}
