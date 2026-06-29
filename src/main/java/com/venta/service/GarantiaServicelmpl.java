package com.venta.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.venta.entity.Cliente;
import com.venta.entity.DetalleVenta;
import com.venta.entity.Garantia;
import com.venta.entity.Venta;
import com.venta.repository.ClienteRepository;
import com.venta.repository.DetalleVentaRepository;
import com.venta.repository.GarantiaRepository;
import com.venta.repository.VentaRepository;

@Service
public class GarantiaServicelmpl implements GarantiaService {

    @Autowired
    private GarantiaRepository garantiaRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private DetalleVentaRepository detalleVentaRepository;
    
    
    
    @Override
    public List<Garantia> listarGarantias() {
        return garantiaRepository.findAll();
    }

    @Override
    public Garantia buscarGarantia(Integer idGarantia) {
        return garantiaRepository.findById(idGarantia).orElse(null);
    }

    @Override
    public Garantia registrarGarantia(Garantia garantia) {

    	if (garantia.getDetalleVenta() == null
    	        || garantia.getDetalleVenta().getIdDetalle() <= 0) {

    	    throw new RuntimeException(
    	            "Debe seleccionar un producto.");

    	}

        // Obtener nuevamente el detalle desde la BD
        Integer idDetalle = garantia.getDetalleVenta().getIdDetalle();

        DetalleVenta detalle = detalleVentaRepository
                .findById(idDetalle)
                .orElseThrow(() ->
                        new RuntimeException("Detalle de venta no encontrado."));

        // Asignar el detalle completo a la garantía
        garantia.setDetalleVenta(detalle);

        // Validar si ya existe una garantía
        if (existeGarantia(detalle.getIdDetalle())) {

            throw new RuntimeException(
                    "Este producto ya tiene una garantía registrada.");

        }

        // Validar que la venta no esté anulada
        if ("ANULADO".equalsIgnoreCase(detalle.getVenta().getEstado())) {

            throw new RuntimeException(
                    "No se puede registrar garantía de una venta anulada.");

        }

        // Validar vigencia
        if (!garantiaVigente(detalle.getIdDetalle())) {

            throw new RuntimeException(
                    "La garantía del producto ya venció.");

        }

        // Generar código de garantía
        Garantia ultima =
                garantiaRepository.findTopByOrderByIdGarantiaDesc();

        String codigo;

        if (ultima == null) {

            codigo = "GAR000001";

        } else {

            int numero =
                    Integer.parseInt(
                            ultima.getCodigo().substring(3));

            codigo =
                    String.format("GAR%06d", numero + 1);

        }

        // Calcular fecha de vencimiento
        int mesesGarantia =
                detalle.getProducto().getGarantiaMeses()
                + detalle.getGarantiaExtendidaMeses();

        LocalDate fechaVencimiento =
                detalle.getVenta()
                       .getFechaVenta()
                       .plusMonths(mesesGarantia);

        // Completar datos de la garantía
        garantia.setCodigo(codigo);

        garantia.setFechaSolicitud(LocalDate.now());

        garantia.setFechaVencimiento(fechaVencimiento);

        garantia.setEstado("REGISTRADA");

        // Guardar
        return garantiaRepository.save(garantia);

    }

	@Override
	public Cliente buscarClientePorDni(String dni) {
		return clienteRepository.findByDni(dni);
	}

	@Override
	public List<Venta> listarVentasCliente(Integer idCliente) {
		return ventaRepository.findByClienteIdClienteAndEstado(idCliente,"ACTIVO");
	}

	@Override
	public List<DetalleVenta> listarDetallesVenta(Integer idVenta) {
		return detalleVentaRepository.findByVentaIdVenta(idVenta);
	}

	@Override
	public boolean garantiaVigente(Integer idDetalle) {

	    DetalleVenta detalle =
	            detalleVentaRepository.findById(idDetalle)
	            .orElse(null);

	    if(detalle == null){

	        return false;

	    }

	    Venta venta = detalle.getVenta();

	    int mesesGarantia =
	            detalle.getProducto().getGarantiaMeses()
	            + detalle.getGarantiaExtendidaMeses();

	    return venta.getFechaVenta()
	            .plusMonths(mesesGarantia)
	            .isAfter(LocalDate.now());

	}
	
	@Override
	public Venta buscarVenta(Integer idVenta) {

	    return ventaRepository.findById(idVenta).orElse(null);

	}

	@Override
	public DetalleVenta buscarDetalleVenta(Integer idDetalle) {
		return detalleVentaRepository.findById(idDetalle).orElse(null);
	}

	@Override
	public String generarCodigo() {

	    Garantia ultima =
	            garantiaRepository.findTopByOrderByIdGarantiaDesc();

	    if (ultima == null) {

	        return "GAR000001";

	    }

	    int numero =
	            Integer.parseInt(
	                    ultima.getCodigo().substring(3));

	    return String.format("GAR%06d", numero + 1);

	}

	@Override
	public boolean existeGarantia(Integer idDetalle) {

	    return garantiaRepository
	            .findByDetalleVentaIdDetalle(idDetalle)
	            != null;

	}

	@Override
	public void cambiarEstado(Integer idGarantia, String estado) {
		 Garantia garantia =
		            garantiaRepository.findById(idGarantia)
		            .orElse(null);

		    if(garantia != null){

		        garantia.setEstado(estado);

		        garantiaRepository.save(garantia);

		    }
		
	}

	@Override
	public long cantidadGarantias() {
		return garantiaRepository.count();
	}

	@Override
	public long cantidadRegistradas() {
		return garantiaRepository
	            .countByEstado("REGISTRADA");
	}

	@Override
	public long cantidadEnProceso() {
		return garantiaRepository
	            .countByEstado("EN PROCESO");
	}

	@Override
	public long cantidadFinalizadas() {
		return garantiaRepository
	            .countByEstado("FINALIZADA");
	}

	@Override
	public List<Garantia> reporteGarantias(LocalDate inicio, LocalDate fin, String garantiaExtendida) {
		List<Garantia> lista;

	    if(inicio != null && fin != null){

	        lista = garantiaRepository
	                .findByFechaSolicitudBetween(inicio, fin);

	    }else{

	        lista = garantiaRepository.findAll();

	    }

	    if("SI".equals(garantiaExtendida)){

	        lista.removeIf(g ->
	                g.getDetalleVenta()
	                 .getGarantiaExtendidaMeses() <= 0);

	    }

	    if("NO".equals(garantiaExtendida)){

	        lista.removeIf(g ->
	                g.getDetalleVenta()
	                 .getGarantiaExtendidaMeses() > 0);

	    }

	    return lista;
	}

	@Override
	public long totalGarantias(LocalDate inicio, LocalDate fin, String garantiaExtendida) {
		return reporteGarantias(inicio,fin,garantiaExtendida).size();
	}

	@Override
	public long totalVigentes(LocalDate inicio, LocalDate fin, String garantiaExtendida) {
		return reporteGarantias(inicio,fin, garantiaExtendida).stream().filter(g ->"VIGENTE".equalsIgnoreCase(g.getEstado())).count();
	}

	@Override
	public long totalVencidas(LocalDate inicio, LocalDate fin, String garantiaExtendida) {
		return reporteGarantias(inicio,fin,garantiaExtendida).stream().filter(g ->"VENCIDA".equalsIgnoreCase(g.getEstado())).count();
	}

	@Override
	public long totalConGarantiaExtendida(LocalDate inicio, LocalDate fin) {
		return garantiaRepository.totalGarantiasExtendidas();
	}

	@Override
	public Double promedioGarantia(LocalDate inicio, LocalDate fin) {
		 Double promedio =garantiaRepository.promedioGarantia();

		 return promedio == null ? 0.0 : promedio;
	}

}