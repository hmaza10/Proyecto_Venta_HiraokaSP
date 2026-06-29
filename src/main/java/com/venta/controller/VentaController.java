package com.venta.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

import com.venta.entity.AsesorVentas;
import com.venta.entity.Cliente;
import com.venta.entity.DetalleVenta;
import com.venta.entity.Pago;
import com.venta.entity.Producto;
import com.venta.entity.Usuario;
import com.venta.entity.Venta;
import com.venta.repository.AsesorVentasRepository;
import com.venta.repository.ClienteRepository;
import com.venta.repository.DetalleVentaRepository;
import com.venta.repository.ProductoRepository;
import com.venta.repository.UsuarioRepository;
import com.venta.repository.VentaRepository;
import com.venta.service.VentaService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/venta")
public class VentaController {

     @Autowired
     private ProductoRepository productoRepository;
     
     @Autowired
     private VentaService ventaService;

     @Autowired
     private ClienteRepository clienteRepository;

     @Autowired
     private AsesorVentasRepository asesorRepository;

     @Autowired
     private VentaRepository ventaRepository;
     
     @Autowired
     private DetalleVentaRepository detalleVentaRepository;
     
     @Autowired
     private UsuarioRepository usuarioRepository;


     
     @GetMapping("/nuevo")
     public String nuevaVenta(Model model,HttpSession session) {

         Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");

         if(usuario != null) {

             model.addAttribute("asesor",usuario.getNombreCompleto());

         }

         model.addAttribute("fechaActual",LocalDate.now());

         model.addAttribute("productos",productoRepository.findAll());

         return "venta/venta";
     }
     
     @GetMapping("/listado")
     public String listadoVentas(Model model) {

         model.addAttribute("ventas",ventaRepository.findAll());

         return "venta/listado";
     }
     
     @PostMapping("/grabar")
     public String grabarVenta(@RequestParam Integer idCliente, @RequestParam String tipoDocumento, @RequestParam String serie, @RequestParam String numeroDocumento, @RequestParam String metodoPago,  @RequestParam(required = false) String tipoTarjeta,
     @RequestParam(required = false) String bancoTarjeta, @RequestParam(required = false) String bancoTransferencia,@RequestParam(required = false) String tipoBilletera,
     @RequestParam(required = false) String numeroOperacionBilletera,
     @RequestParam(required = false) String numeroOperacionTransferencia,  @RequestParam(required = false) Integer numeroCuotas,
     @RequestParam(required = false) Double cuotaInicial, @RequestParam(required = false) Double montoCuota, @RequestParam(required = false) Integer plazoMeses, @RequestParam String tipoEntrega, @RequestParam String observaciones,
     @RequestParam String fechaEmision, @RequestParam String fechaVencimiento, @RequestParam(required = false) String direccionEntrega, @RequestParam(required = false) String referenciaEntrega, @RequestParam(required = false) String telefonoEntrega,
     @RequestParam List<Integer> idProducto, @RequestParam List<Integer> cantidad, @RequestParam List<Integer> mesesGarantiaExtendida, @RequestParam List<Double> costoGarantia, HttpSession session) {

         Cliente cliente = clienteRepository.findById(idCliente).orElse(null);

         Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");

         AsesorVentas asesor = asesorRepository.findByUsuario(usuario);

         Venta venta = new Venta();

         venta.setCliente(cliente);
         venta.setAsesor(asesor);
         venta.setFechaVenta(LocalDate.now());

         venta.setTipoDocumento(tipoDocumento);
         venta.setSerie(serie);
         venta.setNumeroDocumento(numeroDocumento);

         venta.setFechaEmision(LocalDate.parse(fechaEmision));
         venta.setFechaVencimiento(LocalDate.parse(fechaVencimiento));

         venta.setTipoEntrega(tipoEntrega);
         venta.setDireccionEntrega(direccionEntrega);
         venta.setReferenciaEntrega(referenciaEntrega);
         venta.setTelefonoEntrega(telefonoEntrega);

         venta.setObservaciones(observaciones);
         venta.setEstado("ACTIVO");

         
         Pago pago = new Pago();

         pago.setMetodoPago(metodoPago);

         switch (metodoPago) {

             case "CONTADO":
                 break;

             case "TARJETA":

                 pago.setTipoTarjeta(tipoTarjeta);
                 pago.setBanco(bancoTarjeta);
                 pago.setNumeroCuotas(numeroCuotas);

                 break;

             case "TRANSFERENCIA":


            	 pago.setBanco(bancoTransferencia);

            	 pago.setNumeroOperacion(numeroOperacionTransferencia);

                 break;

             case "BILLETERA":

                 pago.setTipoBilletera(tipoBilletera);
                 pago.setNumeroOperacion(numeroOperacionBilletera);

                 break;

             case "CREDITO_HIRAOKA":

                 if (cuotaInicial != null) {
                     pago.setCuotaInicial(BigDecimal.valueOf(cuotaInicial));
                 }

                 if (montoCuota != null) {
                     pago.setMontoCuota(BigDecimal.valueOf(montoCuota));
                 }

                 pago.setPlazoMeses(plazoMeses);

                 pago.setNumeroCuotas(plazoMeses);

                 break;
         }


         List<DetalleVenta> detalles = new ArrayList<>();

         for (int i = 0; i < idProducto.size(); i++) {

             Producto producto = productoRepository
                     .findById(idProducto.get(i))
                     .orElse(null);

             DetalleVenta detalle = new DetalleVenta();

             detalle.setProducto(producto);
             detalle.setCantidad(cantidad.get(i));
             detalle.setGarantiaExtendidaMeses(mesesGarantiaExtendida.get(i));
             detalle.setCostoGarantia(costoGarantia.get(i));

             detalles.add(detalle);
         }

         ventaService.registrarVenta(venta, pago, detalles);

         return "redirect:/venta/nuevo?registrado";
     }
     
     @GetMapping("/buscarCliente")
     public String buscarCliente(@RequestParam String dni, Model model, HttpSession session){

         Cliente cliente = clienteRepository.findByDni(dni);
         Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");

         model.addAttribute("cliente", cliente);
         model.addAttribute("asesor", usuario.getNombreCompleto());
         model.addAttribute( "productos",productoRepository.findAll());

         return "venta/venta";
     }
     
     @PostMapping("/anular")
     public String anularVenta(
             @RequestParam Integer idVenta,
             @RequestParam String usuario,
             @RequestParam String clave,
             RedirectAttributes redirect) {

         Usuario admin =
                 usuarioRepository.findByUsuarioAndClave(usuario, clave);

         if(admin == null){

             redirect.addFlashAttribute(
                     "error",
                     "Usuario o contraseña incorrectos.");

             return "redirect:/venta/listado";
         }

         if(!admin.getRol().equalsIgnoreCase("ADMINISTRADOR")){

             redirect.addFlashAttribute(
                     "error",
                     "Solo un administrador puede anular ventas.");

             return "redirect:/venta/listado";
         }

         Venta venta =
                 ventaRepository.findById(idVenta)
                 .orElse(null);

         if(venta == null){

             redirect.addFlashAttribute(
                     "error",
                     "La venta no existe.");

             return "redirect:/venta/listado";
         }

         if(venta.getEstado().equals("ANULADO")){

             redirect.addFlashAttribute(
                     "error",
                     "La venta ya fue anulada.");

             return "redirect:/venta/listado";
         }

         List<DetalleVenta> detalles =
        	        detalleVentaRepository.findByVenta(venta);

        	for(DetalleVenta d : detalles){

        	    Producto producto = d.getProducto();

        	    producto.setStock(
        	            producto.getStock()
        	            + d.getCantidad());

        	    productoRepository.save(producto);

        	}
        	
        	venta.setEstado("ANULADO");

        	ventaRepository.save(venta);

        	redirect.addFlashAttribute(
        	        "mensaje",
        	        "Venta anulada correctamente.");

        	

         return "redirect:/venta/listado";
     }
     
     @GetMapping("/detalle/{id}")
     public String verDetalle(@PathVariable Integer id,Model model){

         Venta venta =ventaRepository.findById(id).orElse(null);

         List<DetalleVenta> detalles = detalleVentaRepository.findByVenta(venta);

         model.addAttribute("venta", venta);
         model.addAttribute("detalles", detalles);

         return "venta/detalle";
     }
     
     @GetMapping("/pdf/{id}")
     public void generarPdf(
             @PathVariable Integer id,
             HttpServletResponse response) throws Exception {

         Venta venta =
                 ventaRepository.findById(id)
                         .orElse(null);

         List<DetalleVenta> detalles =
                 detalleVentaRepository.findByVenta(venta);

         String nombreArchivo =
                 venta.getSerie()
                         + "-"
                         + venta.getNumeroDocumento()
                         + ".pdf";

         response.setContentType("application/pdf");

         response.setHeader(
                 "Content-Disposition",
                 "attachment; filename=" + nombreArchivo);

         Document document = new Document(
                 PageSize.A4,
                 30,
                 30,
                 25,
                 25);

         PdfWriter.getInstance(
                 document,
                 response.getOutputStream());

         document.open();

         Font titulo = new Font(
                 Font.FontFamily.HELVETICA,
                 16,
                 Font.BOLD);

         Font subtitulo = new Font(
                 Font.FontFamily.HELVETICA,
                 12,
                 Font.BOLD);

         Font normal = new Font(
                 Font.FontFamily.COURIER,
                 10);

         Font negrita = new Font(
                 Font.FontFamily.COURIER,
                 10,
                 Font.BOLD);

         Paragraph empresa =
                 new Paragraph(
                         "HIRAOKA S.A.C.",
                         titulo);

         empresa.setAlignment(Element.ALIGN_CENTER);

         document.add(empresa);

         Paragraph ruc =
                 new Paragraph(
                         "RUC : 20100016681",
                         normal);

         ruc.setAlignment(Element.ALIGN_CENTER);

         document.add(ruc);

         Paragraph direccion =
                 new Paragraph(
                         "Av. Abancay 594 - Lima",
                         normal);

         direccion.setAlignment(Element.ALIGN_CENTER);

         document.add(direccion);

         Paragraph telefono =
                 new Paragraph(
                         "Telefono : (01) 311-9000",
                         normal);

         telefono.setAlignment(Element.ALIGN_CENTER);

         document.add(telefono);

         document.add(new Paragraph(" "));

         Paragraph comprobante =
                 new Paragraph(
                         venta.getTipoDocumento().toUpperCase()
                                 + " ELECTRONICA",
                         subtitulo);

         comprobante.setAlignment(Element.ALIGN_CENTER);

         document.add(comprobante);

         Paragraph numero =
                 new Paragraph(
                         venta.getSerie()
                                 + "-"
                                 + venta.getNumeroDocumento(),
                         negrita);

         numero.setAlignment(Element.ALIGN_CENTER);

         document.add(numero);

         document.add(new Paragraph(
                 "--------------------------------------------------------------",
                 normal));
         
         document.add(new Paragraph(
        	        "CLIENTE",
        	        negrita));

        	document.add(new Paragraph(
        	        "--------------------------------------------------------------",
        	        normal));

        	document.add(new Paragraph(
        	        "DNI        : " + venta.getCliente().getDni(),
        	        normal));

        	document.add(new Paragraph(
        	        "Cliente    : "
        	                + venta.getCliente().getNombres()
        	                + " "
        	                + venta.getCliente().getApellidos(),
        	        normal));

        	document.add(new Paragraph(
        	        "Telefono   : "
        	                + venta.getCliente().getTelefono(),
        	        normal));

        	document.add(new Paragraph(
        	        "Direccion  : "
        	                + venta.getCliente().getDireccion(),
        	        normal));

        	document.add(new Paragraph(" "));
        	
        	document.add(new Paragraph(
        	        "DATOS DE LA VENTA",
        	        negrita));

        	document.add(new Paragraph(
        	        "--------------------------------------------------------------",
        	        normal));

        	document.add(new Paragraph(
        	        "Fecha Venta      : "
        	                + venta.getFechaVenta(),
        	        normal));

        	document.add(new Paragraph(
        	        "Fecha Emision    : "
        	                + venta.getFechaEmision(),
        	        normal));

        	document.add(new Paragraph(
        	        "Fecha Vencimiento: "
        	                + venta.getFechaVencimiento(),
        	        normal));
        	
        	document.add(new Paragraph(
        	        "Tipo Entrega     : "
        	                + venta.getTipoEntrega(),
        	        normal));

        	document.add(new Paragraph(
        	        "Asesor           : "
        	                + venta.getAsesor().getNombres()
        	                + " "
        	                + venta.getAsesor().getApellidos(),
        	        normal));
        	
        	document.add(new Paragraph(
        	        "Metodo de Pago : "
        	        + venta.getPago().getMetodoPago(),
        	        normal));
        	
        	if(venta.getPago().getMetodoPago().equals("TARJETA")){

        	    document.add(new Paragraph(
        	        "Tipo Tarjeta : "
        	        + venta.getPago().getTipoTarjeta(),
        	        normal));

        	    document.add(new Paragraph(
        	        "Banco : "
        	        + venta.getPago().getBanco(),
        	        normal));

        	    document.add(new Paragraph(
        	        "Cuotas : "
        	        + venta.getPago().getNumeroCuotas(),
        	        normal));
        	}
        	
        	if(venta.getPago().getMetodoPago().equals("TRANSFERENCIA")){

        	    document.add(new Paragraph(
        	        "Banco : "
        	        + venta.getPago().getBanco(),
        	        normal));

        	    document.add(new Paragraph(
        	        "Operacion : "
        	        + venta.getPago().getNumeroOperacion(),
        	        normal));
        	}
        	
        	if(venta.getPago().getMetodoPago().equals("BILLETERA")){

        	    document.add(new Paragraph(
        	        "Billetera : "
        	        + venta.getPago().getTipoBilletera(),
        	        normal));

        	    document.add(new Paragraph(
        	        "Operacion : "
        	        + venta.getPago().getNumeroOperacion(),
        	        normal));
        	}
        	
        	if(venta.getPago().getMetodoPago().equals("CREDITO_HIRAOKA")){

        	    document.add(new Paragraph(
        	        "Cuota Inicial : S/ "
        	        + venta.getPago().getCuotaInicial(),
        	        normal));

        	    document.add(new Paragraph(
        	    	    "Saldo Financiado : S/ "
        	    	    + String.format("%.2f",
        	    	        venta.getTotal() - venta.getPago().getCuotaInicial().doubleValue()),
        	    	    normal));

        	    document.add(new Paragraph(
        	        "Plazo : "
        	        + venta.getPago().getPlazoMeses()
        	        + " meses",
        	        normal));

        	    document.add(new Paragraph(
        	        "Monto por Cuota : S/ "
        	        + venta.getPago().getMontoCuota(),
        	        normal));
        	}

        	document.add(new Paragraph(" "));
        	
        	if(venta.getTipoEntrega().equalsIgnoreCase("Delivery")) {

        	    document.add(new Paragraph(
        	            "DATOS DE ENTREGA",
        	            negrita));

        	    document.add(new Paragraph(
        	            "--------------------------------------------------------------",
        	            normal));

        	    document.add(new Paragraph(
        	            "Direccion : "
        	                    + venta.getDireccionEntrega(),
        	            normal));

        	    document.add(new Paragraph(
        	            "Referencia: "
        	                    + venta.getReferenciaEntrega(),
        	            normal));

        	    document.add(new Paragraph(
        	    		"Telefono Contacto : "
        	    		+ venta.getTelefonoEntrega(),
        	    		normal));
        	    
        	    
        	    document.add(new Paragraph(" "));
        	}
        	
        	document.add(new Paragraph(
        	        "PRODUCTOS",
        	        negrita));

        	document.add(new Paragraph(
        	        "--------------------------------------------------------------",
        	        normal));
        	
        	int item = 1;

        	for (DetalleVenta d : detalles) {

        	    document.add(new Paragraph(
        	            item + ". " + d.getProducto().getNombre(),
        	            negrita));
        	    
        	    document.add(new Paragraph(
        	    		"Garantía Fabrica : "
        	    		+ d.getProducto().getGarantiaMeses()
        	    		+ " meses",
        	    		normal));

        	    		document.add(new Paragraph(
        	    		"Garantía Extendida : "
        	    		+ d.getGarantiaExtendidaMeses()
        	    		+ " meses",
        	    		normal));

        	    		document.add(new Paragraph(
        	    		"Costo Garantía : S/ "
        	    		+ String.format("%.2f",
        	    		d.getCostoGarantia()),
        	    		normal));

        	    		document.add(new Paragraph(
        	    		"Cantidad : "
        	    		+ d.getCantidad(),
        	    		normal));

        	    		document.add(new Paragraph(
        	    		"Precio : S/ "
        	    		+ String.format("%.2f",
        	    		d.getPrecioUnitario()),
        	    		normal));

        	    		document.add(new Paragraph(
        	    		"Subtotal : S/ "
        	    		+ String.format("%.2f",
        	    		d.getSubtotal()),
        	    		normal));

        	    document.add(new Paragraph(
        	            "--------------------------------------------------------------",
        	            normal));

        	    item++;
        	}
        	
        	document.add(new Paragraph(" "));

        	document.add(new Paragraph(
        	        "==============================================",
        	        normal));

        	document.add(new Paragraph(
        	        "Subtotal : S/ "
        	                + String.format("%.2f",
        	                venta.getSubtotal()),
        	        negrita));

        	document.add(new Paragraph(
        	        "IGV (18%): S/ "
        	                + String.format("%.2f",
        	                venta.getIgv()),
        	        negrita));

        	document.add(new Paragraph(
        	        "TOTAL    : S/ "
        	                + String.format("%.2f",
        	                venta.getTotal()),
        	        new Font(
        	                Font.FontFamily.COURIER,
        	                12,
        	                Font.BOLD)));

        	document.add(new Paragraph(
        	        "==============================================",
        	        normal));

        	document.add(new Paragraph(" "));
        	
        	if(venta.getObservaciones()!=null &&
        			   !venta.getObservaciones().isBlank()){

        			    document.add(new Paragraph(
        			            "OBSERVACIONES",
        			            negrita));

        			    document.add(new Paragraph(
        			            venta.getObservaciones(),
        			            normal));

        			    document.add(new Paragraph(" "));
        			}
        	
        	document.add(new Paragraph(" "));
        	document.add(new Paragraph(
        	    "Representación impresa del comprobante electrónico.",
        	    normal));

        	document.add(new Paragraph(
        	    "Consulte su validez en:",
        	    normal));

        	document.add(new Paragraph(
        	    "https://e-consulta.sunat.gob.pe",
        	    negrita));
        	
        	document.add(new Paragraph(" "));
        	
        	Paragraph gracias =
        	        new Paragraph(
        	                "¡GRACIAS POR SU COMPRA!",
        	                subtitulo);

        	gracias.setAlignment(Element.ALIGN_CENTER);

        	document.add(gracias);

        	document.add(new Paragraph(" "));

        	Paragraph mensaje =
        	        new Paragraph(
        	                "Conserve este comprobante para cualquier cambio o garantia.",
        	                normal);

        	mensaje.setAlignment(Element.ALIGN_CENTER);

        	document.add(mensaje);

        	document.add(new Paragraph(" "));

        	Paragraph asesor =
        	        new Paragraph(
        	                "Asesor : "
        	                        + venta.getAsesor().getNombres()
        	                        + " "
        	                        + venta.getAsesor().getApellidos(),
        	                normal);

        	asesor.setAlignment(Element.ALIGN_CENTER);

        	document.add(asesor);

        	document.add(new Paragraph(" "));

        	Paragraph empresaFinal =
        	        new Paragraph(
        	                "HIRAOKA S.A.C.",
        	                subtitulo);

        	empresaFinal.setAlignment(Element.ALIGN_CENTER);

        	document.add(empresaFinal);

        	document.close();
        	}
     
     
     @GetMapping("/siguienteNumero")
     @ResponseBody
     public String siguienteNumero(
             @RequestParam String serie) {

         return ventaService.obtenerSiguienteNumero(serie);
     }
}
