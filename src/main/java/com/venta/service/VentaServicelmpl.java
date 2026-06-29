package com.venta.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.venta.entity.DetalleVenta;
import com.venta.entity.Pago;
import com.venta.entity.Producto;
import com.venta.entity.Venta;
import com.venta.repository.VentaRepository;

import jakarta.transaction.Transactional;

import com.venta.repository.*;

@Service
public class VentaServicelmpl implements VentaService{

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private DetalleVentaRepository detalleVentaRepository;

    @Autowired
    private ProductoRepository productoRepository;
    
    @Autowired
    private PagoRepository pagoRepository;
	
	
	@Override
	public List<Venta> listarVentas() {
		return ventaRepository.findAll();
	}

	@Override
	public Venta buscarVenta(Integer idVenta) {
		return ventaRepository.findById(idVenta).orElse(null);
	}

	@Override
	@Transactional
	public Venta registrarVenta(Venta venta, Pago pago, List<DetalleVenta> detalles) {

	    double subtotalGeneral = 0;

	    // Calcular subtotal de cada detalle
	    for (DetalleVenta detalle : detalles) {

	        Producto producto = productoRepository
	                .findById(detalle.getProducto().getIdProducto())
	                .orElse(null);

	        if (producto == null) {
	            throw new RuntimeException("Producto no encontrado");
	        }

	        // Validar stock
	        if (producto.getStock() < detalle.getCantidad()) {
	            throw new RuntimeException(
	                    "Stock insuficiente para: "
	                    + producto.getNombre());
	        }

	        double subtotalDetalle =
	                detalle.getCantidad() * producto.getPrecio();

	        // Costo de garantía extendida
	        double costoGarantia = 0;

	        switch (detalle.getGarantiaExtendidaMeses()) {

	            case 12:
	                costoGarantia = 100;
	                break;

	            case 24:
	                costoGarantia = 180;
	                break;

	            case 36:
	                costoGarantia = 250;
	                break;

	            default:
	                costoGarantia = 0;
	        }

	        detalle.setCostoGarantia(costoGarantia);

	        subtotalDetalle += costoGarantia;

	        detalle.setPrecioUnitario(producto.getPrecio());
	        detalle.setSubtotal(subtotalDetalle);

	        subtotalGeneral += subtotalDetalle;

	        // Actualizar stock
	        producto.setStock(producto.getStock() - detalle.getCantidad());

	        productoRepository.save(producto);
	    }

	    // Calcular totales
	    double igv = subtotalGeneral * 0.18;
	    double total = subtotalGeneral + igv;

	    venta.setSubtotal(subtotalGeneral);
	    venta.setIgv(igv);
	    venta.setTotal(total);

	    // Guardar venta
	    Venta ventaGuardada = ventaRepository.save(venta);

	    // Asociar y guardar el pago
	    pago.setVenta(ventaGuardada);
	    pagoRepository.save(pago);

	    // Guardar detalles
	    for (DetalleVenta detalle : detalles) {

	        detalle.setVenta(ventaGuardada);

	        detalleVentaRepository.save(detalle);
	    }

	    return ventaGuardada;
	}

	@Override
	public long cantidadVentas() {
		return ventaRepository.cantidadVentas();
	}

	@Override
	public double totalVentas() {
		Double total = ventaRepository.totalVentas();

	    return total == null ? 0 : total;
	}

	@Override
	public List<Venta> reporteVentas(LocalDate inicio, LocalDate fin) {
		return ventaRepository.reporteVentas(inicio, fin);
	}

	@Override
	public Long totalVentasPeriodo(LocalDate inicio, LocalDate fin) {
		return ventaRepository.totalVentasPeriodo(inicio, fin);
	}

	@Override
	public Double montoVentasPeriodo(LocalDate inicio, LocalDate fin) {
		return ventaRepository.montoVentasPeriodo(inicio, fin);
	}

	@Override
	public Double promedioVentasPeriodo(LocalDate inicio, LocalDate fin) {
		return ventaRepository.promedioVentasPeriodo(inicio, fin);
	}

	@Override
	public Long ventasAnuladas(LocalDate inicio, LocalDate fin) {
		return ventaRepository.ventasAnuladas(inicio, fin);

	}
	
	@Override
	public Long ventasCredito(LocalDate inicio, LocalDate fin) {

	    return ventaRepository.ventasCredito(inicio, fin);

	}

	@Override
	public String obtenerSiguienteNumero(String serie) {
		
		Venta venta = ventaRepository.findTopBySerieOrderByNumeroDocumentoDesc(serie);

	    if (venta == null) {
	        return "00000001";
	    }

	    int numero = Integer.parseInt(venta.getNumeroDocumento());

	    numero++;

	    return String.format("%08d", numero);
	}

}
