package com.venta.service;

import java.time.LocalDate;
import java.util.List;

import com.venta.entity.Cliente;
import com.venta.entity.DetalleVenta;
import com.venta.entity.Garantia;
import com.venta.entity.Venta;

public interface GarantiaService {

    List<Garantia> listarGarantias();

    Garantia buscarGarantia(Integer idGarantia);

    Garantia registrarGarantia(Garantia garantia);

    Cliente buscarClientePorDni(String dni);

    List<Venta> listarVentasCliente(Integer idCliente);

    List<DetalleVenta> listarDetallesVenta(Integer idVenta);

    boolean garantiaVigente(Integer idDetalle);
    
    Venta buscarVenta(Integer idVenta);
    
    DetalleVenta buscarDetalleVenta(Integer idDetalle);
    
    String generarCodigo();

    boolean existeGarantia(Integer idDetalle);
    
    void cambiarEstado(Integer idGarantia, String estado);
    
    long cantidadGarantias();

    long cantidadRegistradas();

    long cantidadEnProceso();

    long cantidadFinalizadas();
    
    List<Garantia> reporteGarantias(
            LocalDate inicio,
            LocalDate fin,
            String garantiaExtendida);

    long totalGarantias(
            LocalDate inicio,
            LocalDate fin,
            String garantiaExtendida);

    long totalVigentes(
            LocalDate inicio,
            LocalDate fin,
            String garantiaExtendida);

    long totalVencidas(
            LocalDate inicio,
            LocalDate fin,
            String garantiaExtendida);

    long totalConGarantiaExtendida(
            LocalDate inicio,
            LocalDate fin);

    Double promedioGarantia(
            LocalDate inicio,
            LocalDate fin);

}