package com.venta.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

import com.venta.entity.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Integer>{

	Producto findByCodigo(String codigo);

    List<Producto> findByEstado(String estado);
}
