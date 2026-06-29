package com.venta.service;

import java.time.LocalDate;
import java.util.List;

import com.venta.entity.DetalleVenta;
import com.venta.entity.Pago;
import com.venta.entity.Venta;

public interface VentaService {

	List<Venta> listarVentas();

    Venta buscarVenta(Integer idVenta);

    Venta registrarVenta(Venta venta,Pago pago,List<DetalleVenta> detalles);
    
    long cantidadVentas();

    double totalVentas();
    
    List<Venta> reporteVentas(LocalDate inicio,
            LocalDate fin);

    Long totalVentasPeriodo(LocalDate inicio,
          LocalDate fin);

    Double montoVentasPeriodo(LocalDate inicio,
            LocalDate fin);

    Double promedioVentasPeriodo(LocalDate inicio,
               LocalDate fin);
    
    Long ventasAnuladas(LocalDate inicio, LocalDate fin);
    
    Long ventasCredito(LocalDate inicio, LocalDate fin);
    
    public String obtenerSiguienteNumero(String serie);

}
