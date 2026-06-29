package com.venta.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.venta.entity.Cliente;
import com.venta.entity.Venta;
import com.venta.entity.DetalleVenta;

import com.venta.entity.Garantia;
import com.venta.service.GarantiaService;

@Controller
@RequestMapping("/garantia")
public class GarantiaController {

    @Autowired
    private GarantiaService garantiaService;

    @GetMapping("/listado")
    public String listado(@RequestParam(required = false) String ok,
                          Model model) {

        model.addAttribute("garantias",
                garantiaService.listarGarantias());

        if (ok != null) {

            model.addAttribute("mensaje",
                    "Garantía registrada correctamente.");

        }

        return "garantia/listado";

    }
    
    @GetMapping("/nuevo")
    public String nuevo(Model model) {

        Garantia garantia = new Garantia();

        garantia.setCodigo(
                garantiaService.generarCodigo());

        garantia.setFechaSolicitud(LocalDate.now());

        garantia.setEstado("REGISTRADA");

        model.addAttribute("garantia", garantia);

        model.addAttribute("ventas", List.of());

        model.addAttribute("detalles", List.of());

        model.addAttribute("detalleSeleccionado", null);

        model.addAttribute("vigente", false);

        return "garantia/nuevo";

    }
    
    @PostMapping("/buscarCliente")
    public String buscarCliente(@RequestParam("dni") String dni,
                                Model model) {

        Cliente cliente = garantiaService.buscarClientePorDni(dni);

        Garantia garantia = new Garantia();
        garantia.setCodigo(garantiaService.generarCodigo());
        garantia.setFechaSolicitud(LocalDate.now());
        garantia.setEstado("REGISTRADA");

        if (cliente == null) {

            model.addAttribute("error","Cliente no encontrado.");

            model.addAttribute("garantia", garantia);
            model.addAttribute("ventas", List.of());
            model.addAttribute("detalles", List.of());

            model.addAttribute("fechasVencimiento", Map.of());
            model.addAttribute("garantiasVigentes", Map.of());

            model.addAttribute("detalleSeleccionado", null);
            model.addAttribute("vigente", false);

            return "garantia/nuevo";
        }

        List<Venta> ventas =
                garantiaService.listarVentasCliente(cliente.getIdCliente());

        model.addAttribute("cliente", cliente);
        model.addAttribute("ventas", ventas);
        model.addAttribute("detalles", List.of());

        model.addAttribute("fechasVencimiento", Map.of());
        model.addAttribute("garantiasVigentes", Map.of());

        model.addAttribute("detalleSeleccionado", null);
        model.addAttribute("vigente", false);
        model.addAttribute("garantia", garantia);

        return "garantia/nuevo";
    }
    
    @GetMapping("/seleccionarVenta/{idVenta}")
    public String seleccionarVenta(@PathVariable Integer idVenta,
                                   Model model) {

        Venta venta = garantiaService.buscarVenta(idVenta);

        if (venta == null) {
            return "redirect:/garantia/nuevo";
        }

        Garantia garantia = new Garantia();
        garantia.setCodigo(garantiaService.generarCodigo());
        garantia.setFechaSolicitud(LocalDate.now());
        garantia.setEstado("REGISTRADA");

        Cliente cliente = venta.getCliente();

        List<Venta> ventas =
                garantiaService.listarVentasCliente(cliente.getIdCliente());

        List<DetalleVenta> detalles =
                garantiaService.listarDetallesVenta(idVenta);

        //===========================
        // NUEVO
        //===========================

        Map<Integer, LocalDate> fechasVencimiento = new HashMap<>();
        Map<Integer, Boolean> garantiasVigentes = new HashMap<>();

        for (DetalleVenta d : detalles) {

            int meses =
                    d.getProducto().getGarantiaMeses()
                    + d.getGarantiaExtendidaMeses();

            LocalDate vence =
                    venta.getFechaVenta().plusMonths(meses);

            fechasVencimiento.put(d.getIdDetalle(), vence);

            garantiasVigentes.put(
                    d.getIdDetalle(),
                    vence.isAfter(LocalDate.now())
            );
        }

        model.addAttribute("fechasVencimiento", fechasVencimiento);
        model.addAttribute("garantiasVigentes", garantiasVigentes);

        //===========================

        model.addAttribute("garantia", garantia);
        model.addAttribute("cliente", cliente);
        model.addAttribute("ventas", ventas);
        model.addAttribute("ventaSeleccionada", venta);
        model.addAttribute("detalles", detalles);
        model.addAttribute("detalleSeleccionado", null);
        model.addAttribute("vigente", false);

        return "garantia/nuevo";
    }
    
    @GetMapping("/seleccionarDetalle/{idDetalle}")
    public String seleccionarDetalle(@PathVariable Integer idDetalle,
                                     Model model) {

        DetalleVenta detalle =
                garantiaService.buscarDetalleVenta(idDetalle);

        if(detalle == null){

            return "redirect:/garantia/nuevo";

        }

        Venta venta = detalle.getVenta();

        Cliente cliente = venta.getCliente();

        List<Venta> ventas =
                garantiaService.listarVentasCliente(cliente.getIdCliente());

        List<DetalleVenta> detalles =
                garantiaService.listarDetallesVenta(venta.getIdVenta());



        boolean vigente =
                garantiaService.garantiaVigente(idDetalle);

        boolean yaRegistrada =
                garantiaService.existeGarantia(idDetalle);

        int mesesTotales =
                detalle.getProducto().getGarantiaMeses()
                + detalle.getGarantiaExtendidaMeses();

        LocalDate fechaVencimiento =
                venta.getFechaVenta()
                     .plusMonths(mesesTotales);

        Garantia garantia = new Garantia();

        garantia.setCodigo(
                garantiaService.generarCodigo());

        garantia.setFechaSolicitud(LocalDate.now());

        garantia.setEstado("REGISTRADA");

        garantia.setDetalleVenta(detalle);



        model.addAttribute("cliente", cliente);
        
        Map<Integer, LocalDate> fechasVencimiento = new HashMap<>();
        Map<Integer, Boolean> garantiasVigentes = new HashMap<>();

        for (DetalleVenta d : detalles) {

            int meses = d.getProducto().getGarantiaMeses()
                    + d.getGarantiaExtendidaMeses();

            LocalDate fecha =
                    d.getVenta()
                     .getFechaVenta()
                     .plusMonths(meses);

            fechasVencimiento.put(d.getIdDetalle(), fecha);

            garantiasVigentes.put(
                    d.getIdDetalle(),
                    fecha.isAfter(LocalDate.now())
            );

        }
        
        model.addAttribute("fechasVencimiento", fechasVencimiento);
        
        model.addAttribute("garantiasVigentes", garantiasVigentes);

        model.addAttribute("ventas", ventas);

        model.addAttribute("ventaSeleccionada", venta);

        model.addAttribute("detalles", detalles);

        model.addAttribute("detalleSeleccionado", detalle);

        model.addAttribute("fechaCompra",
                venta.getFechaVenta());

        model.addAttribute("fechaRegistroGarantia",
                LocalDate.now());

        model.addAttribute("fechaVencimiento",
                fechaVencimiento);

        model.addAttribute("vigente",
                vigente);

        model.addAttribute("yaRegistrada",
                yaRegistrada);

        model.addAttribute("garantia",
                garantia);


        if("ANULADO".equalsIgnoreCase(venta.getEstado())){

            model.addAttribute(
                    "error",
                    "No es posible registrar garantía porque la venta fue anulada.");

        }

        if(!vigente){

            model.addAttribute(
                    "error",
                    "La garantía del producto ya venció.");

        }

        if(yaRegistrada){

            model.addAttribute(
                    "error",
                    "Este producto ya tiene una garantía registrada.");

        }

        return "garantia/nuevo";
    }
    
    @PostMapping("/registrar")
    public String registrarGarantia(@ModelAttribute Garantia garantia,
                                    Model model) {

        try {

            garantiaService.registrarGarantia(garantia);

            return "redirect:/garantia/nuevo?ok";

        } catch (RuntimeException e) {

            DetalleVenta detalle =
                    garantiaService.buscarDetalleVenta(
                            garantia.getDetalleVenta().getIdDetalle());

            Venta venta = detalle.getVenta();

            Cliente cliente = venta.getCliente();

            List<Venta> ventas =
                    garantiaService.listarVentasCliente(cliente.getIdCliente());

            List<DetalleVenta> detalles =
                    garantiaService.listarDetallesVenta(venta.getIdVenta());

            boolean vigente =
                    garantiaService.garantiaVigente(detalle.getIdDetalle());

            boolean yaRegistrada =
                    garantiaService.existeGarantia(detalle.getIdDetalle());

            int mesesTotales =
                    detalle.getProducto().getGarantiaMeses()
                    + detalle.getGarantiaExtendidaMeses();

            LocalDate fechaVencimiento =
                    venta.getFechaVenta()
                         .plusMonths(mesesTotales);

            Map<Integer, LocalDate> fechasVencimiento = new HashMap<>();
            Map<Integer, Boolean> garantiasVigentes = new HashMap<>();

            for (DetalleVenta d : detalles) {

                int meses =
                        d.getProducto().getGarantiaMeses()
                        + d.getGarantiaExtendidaMeses();

                LocalDate fecha =
                        d.getVenta()
                         .getFechaVenta()
                         .plusMonths(meses);

                fechasVencimiento.put(d.getIdDetalle(), fecha);

                garantiasVigentes.put(
                        d.getIdDetalle(),
                        fecha.isAfter(LocalDate.now())
                );
            }

            garantia.setDetalleVenta(detalle);

            if (garantia.getFechaSolicitud() == null) {
                garantia.setFechaSolicitud(LocalDate.now());
            }

            model.addAttribute("error", e.getMessage());

            model.addAttribute("cliente", cliente);
            model.addAttribute("ventas", ventas);
            model.addAttribute("ventaSeleccionada", venta);
            model.addAttribute("detalles", detalles);
            model.addAttribute("detalleSeleccionado", detalle);

            model.addAttribute("fechasVencimiento", fechasVencimiento);
            model.addAttribute("garantiasVigentes", garantiasVigentes);

            model.addAttribute("fechaCompra", venta.getFechaVenta());
            model.addAttribute("fechaRegistroGarantia", garantia.getFechaSolicitud());
            model.addAttribute("fechaVencimiento", fechaVencimiento);

            model.addAttribute("vigente", vigente);
            model.addAttribute("yaRegistrada", yaRegistrada);

            model.addAttribute("garantia", garantia);

            return "garantia/nuevo";
        }

    }
    

    @GetMapping("/detalle/{id}")
    public String verDetalle(@PathVariable Integer id,
                             Model model) {

        Garantia garantia = garantiaService.buscarGarantia(id);

        if (garantia == null) {

            model.addAttribute("error", "La garantía no existe.");

            return "redirect:/garantia/listado";
        }

        model.addAttribute("garantia", garantia);

        return "garantia/detalle";
    }
       
    @GetMapping("/estado/{id}")
    public String cambiarEstado(@PathVariable Integer id,
                                Model model){

        Garantia garantia =
                garantiaService.buscarGarantia(id);

        if(garantia == null){

            return "redirect:/garantia/listado";

        }

        model.addAttribute("garantia", garantia);

        return "garantia/estado";
    }
    
    @PostMapping("/estado")
    public String guardarEstado(@RequestParam Integer idGarantia,
                                @RequestParam String estado){

        garantiaService.cambiarEstado(
                idGarantia,
                estado);

        return "redirect:/garantia/listado";
    }
    

}