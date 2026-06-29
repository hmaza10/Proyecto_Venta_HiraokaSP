package com.venta.controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.venta.service.VentaService;
import com.venta.service.GarantiaService;

@Controller
@RequestMapping("/inicio")
public class InicioAsesorController {

	 @Autowired
	    private VentaService ventaService;

	    @Autowired
	    private GarantiaService garantiaService;

	    @GetMapping("/inicioAsesor")
	    public String inicioAsesor(Model model) {

	        // Estadísticas
	    	model.addAttribute(
	    	        "ventasHoy",
	    	        ventaService.listarVentas()
	    	                    .stream()
	    	                    .filter(v -> v.getEstado().equals("ACTIVO"))
	    	                    .filter(v -> v.getFechaVenta().equals(LocalDate.now()))
	    	                    .count());

	    	model.addAttribute(
	    		    "ingresosHoy",
	    		    ventaService.listarVentas()
	    		        .stream()
	    		        .filter(v -> "ACTIVO".equals(v.getEstado()))
	    		        .filter(v -> v.getFechaVenta().equals(LocalDate.now()))
	    		        .mapToDouble(v -> v.getTotal())
	    		        .sum()
	    		);

	        model.addAttribute(
	                "garantiasHoy",
	                garantiaService.listarGarantias()
	                               .stream()
	                               .filter(g -> g.getFechaSolicitud()
	                                       .equals(LocalDate.now()))
	                               .count());

	        // Panel operativo
	        model.addAttribute(
	                "totalVentas",
	                ventaService.listarVentas()
	                            .stream()
	                            .filter(v -> v.getEstado().equals("ACTIVO"))
	                            .count());

	        model.addAttribute(
	                "totalGarantias",
	                garantiaService.listarGarantias().size());

	        // Últimos movimientos
	        model.addAttribute(
	                "ultimasVentas",
	                ventaService.listarVentas());

	        model.addAttribute(
	                "ultimasGarantias",
	                garantiaService.listarGarantias());

	        return "inicio/inicioAsesor";
	    }


}
