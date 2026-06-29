package com.venta.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.venta.entity.Venta;

public interface VentaRepository extends JpaRepository<Venta, Integer>{

	Venta findTopByTipoDocumentoOrderByIdVentaDesc(String tipoDocumento);
	
	Venta findTopBySerieOrderByNumeroDocumentoDesc(String serie);
	
	List<Venta> findByClienteIdCliente(Integer idCliente);
	
	List<Venta> findByClienteIdClienteAndEstado(Integer idCliente,String estado);
	
	@Query("SELECT COUNT(v) FROM Venta v")
    long cantidadVentas();

    @Query("SELECT COALESCE(SUM(v.total),0) FROM Venta v") Double totalVentas();
    
            @Query("""
    		SELECT v
    		FROM Venta v
    		WHERE (:inicio IS NULL OR v.fechaVenta >= :inicio)
    		AND (:fin IS NULL OR v.fechaVenta <= :fin)
    		ORDER BY v.fechaVenta DESC
    		""")
    		List<Venta> reporteVentas(LocalDate inicio,
    		                          LocalDate fin);


            @Query("""
            		SELECT COUNT(v)
            		FROM Venta v
            		WHERE v.estado = 'ACTIVO'
            		AND (:inicio IS NULL OR v.fechaVenta >= :inicio)
            		AND (:fin IS NULL OR v.fechaVenta <= :fin)
            		""")
            		Long totalVentasPeriodo(LocalDate inicio, LocalDate fin);


            @Query("""
            		SELECT COALESCE(SUM(v.total),0)
            		FROM Venta v
            		WHERE v.estado = 'ACTIVO'
            		AND (:inicio IS NULL OR v.fechaVenta >= :inicio)
            		AND (:fin IS NULL OR v.fechaVenta <= :fin)
            		""")
            		Double montoVentasPeriodo(LocalDate inicio,
            		                          LocalDate fin);


            @Query("""
            		SELECT COALESCE(AVG(v.total),0)
            		FROM Venta v
            		WHERE v.estado = 'ACTIVO'
            		AND (:inicio IS NULL OR v.fechaVenta >= :inicio)
            		AND (:fin IS NULL OR v.fechaVenta <= :fin)
            		""")
            		Double promedioVentasPeriodo(LocalDate inicio,
            		                             LocalDate fin);
    		
    		@Query("""
    				SELECT COUNT(v)
    				FROM Venta v
    				WHERE v.estado='ANULADO'
    				AND
    				(:inicio IS NULL OR v.fechaVenta >= :inicio)
    				AND
    				(:fin IS NULL OR v.fechaVenta <= :fin)
    				""")
    				Long ventasAnuladas(LocalDate inicio,
    				                    LocalDate fin);
    		
    		@Query("""
    				SELECT COUNT(v)
    				FROM Venta v
    				JOIN Pago p ON p.venta.idVenta = v.idVenta
    				WHERE p.metodoPago='CREDITO_HIRAOKA'
    				AND (:inicio IS NULL OR v.fechaVenta>=:inicio)
    				AND (:fin IS NULL OR v.fechaVenta<=:fin)
    				""")
    				Long ventasCredito(LocalDate inicio, LocalDate fin);
    		
    		
}
