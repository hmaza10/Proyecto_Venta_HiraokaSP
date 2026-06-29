package com.venta.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.venta.entity.DetalleVenta;
import com.venta.entity.Venta;

public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Integer>{

	List<DetalleVenta> findByVenta(Venta venta);
	
	List<DetalleVenta> findByVentaIdVenta(Integer idVenta);
	
}
