package com.venta.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.venta.entity.Garantia;

public interface GarantiaRepository extends JpaRepository<Garantia, Integer>{

	Garantia findTopByOrderByIdGarantiaDesc();
	
	List<Garantia> findByEstado(String estado);
	
	Garantia findByDetalleVentaIdDetalle(Integer idDetalle);
	
	long countByEstado(String estado);
	
	List<Garantia> findByFechaSolicitudBetween(
	        LocalDate inicio,
	        LocalDate fin);

	long countByFechaSolicitudBetween(
	        LocalDate inicio,
	        LocalDate fin);

	long countByEstadoAndFechaSolicitudBetween(
	        String estado,
	        LocalDate inicio,
	        LocalDate fin);
	
	
	@Query("""
			SELECT COUNT(g)
			FROM Garantia g
			WHERE g.detalleVenta.garantiaExtendidaMeses > 0
			""")
			long totalGarantiasExtendidas();
	
	@Query("""
			SELECT AVG(
			g.detalleVenta.producto.garantiaMeses +
			g.detalleVenta.garantiaExtendidaMeses
			)
			FROM Garantia g
			""")
			Double promedioGarantia();
}
