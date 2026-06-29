package com.venta.controller;

import java.time.LocalDate;
import java.util.List;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.venta.entity.Garantia;
import com.venta.entity.Venta;
import com.venta.service.GarantiaService;
import com.venta.service.VentaService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import jakarta.servlet.http.HttpServletResponse;

@Controller
public class ReportesController {

	@Autowired
	private VentaService ventaService;
	
	@Autowired
	private GarantiaService garantiaService;
	
	
    @GetMapping("/reportes")
    public String inicioReportes() {

        return "reportes/index";

    }
    
    @GetMapping("/reportes/ventas")
    public String reporteVentas(

            @RequestParam(required = false) LocalDate inicio,
            @RequestParam(required = false) LocalDate fin,

            Model model){

        model.addAttribute("inicio", inicio);
        model.addAttribute("fin", fin);

        model.addAttribute(
                "ventas",
                ventaService.reporteVentas(inicio, fin));

        model.addAttribute(
                "totalVentas",
                ventaService.totalVentasPeriodo(inicio, fin));

        model.addAttribute(
                "montoTotal",
                ventaService.montoVentasPeriodo(inicio, fin));

        model.addAttribute(
                "ticketPromedio",
                ventaService.promedioVentasPeriodo(inicio, fin));
        
        model.addAttribute(
                "ventasCredito",
                ventaService.ventasCredito(inicio, fin));
        
        

        return "reportes/ventas";

    }
    
    @GetMapping("/reportes/ventas/pdf")
    public void exportarPDF(@RequestParam(required = false) LocalDate inicio, @RequestParam(required = false) LocalDate fin,
    HttpServletResponse response) throws Exception {
    	
    	List<Venta> ventas =
    	        ventaService.reporteVentas(inicio, fin);

    	Long totalVentas =
    	        ventaService.totalVentasPeriodo(inicio, fin);

    	Double montoVentas =
    	        ventaService.montoVentasPeriodo(inicio, fin);

    	Double ticketPromedio =
    	        ventaService.promedioVentasPeriodo(inicio, fin);

    	Long ventasCredito =
    	        ventaService.ventasCredito(inicio, fin);
    	
    	
    	response.setContentType("application/pdf");

    	response.setHeader(
    	        "Content-Disposition",
    	        "attachment; filename=ReporteVentas.pdf");
    	
    	Document documento =
    	        new Document(PageSize.A4.rotate());

    	PdfWriter.getInstance(
    	        documento,
    	        response.getOutputStream());

    	documento.open();
    	
    	Font titulo =
    	        new Font(
    	                Font.FontFamily.HELVETICA,
    	                20,
    	                Font.BOLD);

    	Font subtitulo =
    	        new Font(
    	                Font.FontFamily.HELVETICA,
    	                11);

    	Font negrita =
    	        new Font(
    	                Font.FontFamily.HELVETICA,
    	                11,
    	                Font.BOLD);
    	
    	Paragraph p1 =
    	        new Paragraph(
    	                "HIRAOKA",
    	                titulo);

    	p1.setAlignment(Element.ALIGN_CENTER);

    	documento.add(p1);

    	documento.add(new Paragraph(" "));

    	Paragraph p2 =
    	        new Paragraph(
    	                "REPORTE GENERAL DE VENTAS",
    	                negrita);

    	p2.setAlignment(Element.ALIGN_CENTER);

    	documento.add(p2);

    	documento.add(new Paragraph(" "));
    	
    	documento.add(new Paragraph(
    	        "Fecha de generación : "
    	        + LocalDate.now()));

    	documento.add(new Paragraph(
    	        "Desde : "
    	        + (inicio==null?"TODAS":inicio)));

    	documento.add(new Paragraph(
    	        "Hasta : "
    	        + (fin==null?"TODAS":fin)));

    	documento.add(new Paragraph(" "));
    	
    	PdfPTable resumen = new PdfPTable(4);

    	resumen.setWidthPercentage(100);

    	resumen.setSpacingBefore(10);

    	resumen.setSpacingAfter(20);

    	resumen.setWidths(new float[]{2,2,2,2});

    	PdfPCell c1 = new PdfPCell(
    	        new Phrase("Total Ventas\n" + totalVentas));

    	c1.setHorizontalAlignment(Element.ALIGN_CENTER);

    	PdfPCell c2 = new PdfPCell(
    	        new Phrase("Monto Vendido\nS/ " +
    	                String.format("%.2f", montoVentas)));

    	c2.setHorizontalAlignment(Element.ALIGN_CENTER);

    	PdfPCell c3 = new PdfPCell(
    	        new Phrase("Ticket Promedio\nS/ " +
    	                String.format("%.2f", ticketPromedio)));

    	c3.setHorizontalAlignment(Element.ALIGN_CENTER);

    	PdfPCell c4 = new PdfPCell(
    	        new Phrase("Ventas Crédito\n" +
    	                ventasCredito));

    	c4.setHorizontalAlignment(Element.ALIGN_CENTER);

    	resumen.addCell(c1);

    	resumen.addCell(c2);

    	resumen.addCell(c3);

    	resumen.addCell(c4);

    	documento.add(resumen);
    	
    	PdfPTable tabla = new PdfPTable(9);

    	tabla.setWidthPercentage(100);

    	tabla.setWidths(new float[]{
    	        0.7f,
    	        1.2f,
    	        2.6f,
    	        2.0f,
    	        2.3f,
    	        1.3f,
    	        1.0f,
    	        1.2f,
    	        1.1f
    	});
    	
    	tabla.addCell(encabezado("N°"));
    	tabla.addCell(encabezado("Fecha"));
    	tabla.addCell(encabezado("Documento"));
    	tabla.addCell(encabezado("Cliente"));
    	tabla.addCell(encabezado("Asesor"));
    	tabla.addCell(encabezado("Subtotal"));
    	tabla.addCell(encabezado("IGV"));
    	tabla.addCell(encabezado("Total"));
    	tabla.addCell(encabezado("Estado"));
    	
    	int contador = 1;

    	for(Venta v : ventas){

    	    tabla.addCell(String.valueOf(contador++));

    	    tabla.addCell(
    	            v.getFechaVenta().toString());

    	    tabla.addCell(
    	            v.getTipoDocumento()
    	            + " - "
    	            + v.getSerie()
    	            + " - "
    	            + v.getNumeroDocumento());

    	    tabla.addCell(
    	            v.getCliente().getNombres()
    	            + " - "
    	            +v.getCliente().getApellidos());

    	    tabla.addCell(
    	            v.getAsesor()
    	             .getUsuario()
    	             .getNombreCompleto());

    	    tabla.addCell(
    	            String.format("S/ %.2f",
    	            v.getSubtotal()));

    	    tabla.addCell(
    	            String.format("S/ %.2f",
    	            v.getIgv()));

    	    tabla.addCell(
    	            String.format("S/ %.2f",
    	            v.getTotal()));

    	    tabla.addCell(
    	            v.getEstado());

    	}
    	
    	documento.add(tabla);
    	
    	documento.close();
    	
    	

    }
    
    private PdfPCell encabezado(String texto){

	    PdfPCell cell =
	            new PdfPCell(new Phrase(texto));

	    cell.setBackgroundColor(
	            new BaseColor(215,25,32));

	    cell.setHorizontalAlignment(
	            Element.ALIGN_CENTER);

	    cell.setVerticalAlignment(
	            Element.ALIGN_MIDDLE);

	    cell.setPadding(6);

	    return cell;

	}
    
    @GetMapping("/reportes/ventas/excel")
    public void exportarExcel(@RequestParam(required = false) LocalDate inicio,
    @RequestParam(required = false) LocalDate fin,
    HttpServletResponse response) throws Exception {
    	
    	List<Venta> ventas =
    	        ventaService.reporteVentas(inicio, fin);
    	
    	response.setContentType(
    	        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    	response.setHeader(
    	        "Content-Disposition",
    	        "attachment; filename=ReporteVentas.xlsx");
    	
    	Workbook workbook = new XSSFWorkbook();

    	Sheet sheet =
    	        workbook.createSheet("Reporte Ventas");
    	
    	Row titulo = sheet.createRow(0);

    	titulo.createCell(0)
    	      .setCellValue("REPORTE GENERAL DE VENTAS");
    	
    	Row cabecera = sheet.createRow(2);

    	cabecera.createCell(0).setCellValue("N°");
    	cabecera.createCell(1).setCellValue("Fecha");
    	cabecera.createCell(2).setCellValue("Documento");
    	cabecera.createCell(3).setCellValue("Cliente");
    	cabecera.createCell(4).setCellValue("Asesor");
    	cabecera.createCell(5).setCellValue("Subtotal");
    	cabecera.createCell(6).setCellValue("IGV");
    	cabecera.createCell(7).setCellValue("Total");
    	cabecera.createCell(8).setCellValue("Estado");
    	
    	int fila = 3;

    	int numero = 1;

    	for(Venta v : ventas){

    	    Row row = sheet.createRow(fila++);

    	    row.createCell(0).setCellValue(numero++);

    	    row.createCell(1)
    	       .setCellValue(v.getFechaVenta().toString());

    	    row.createCell(2)
    	       .setCellValue(
    	            v.getTipoDocumento()
    	            +" - "
    	            +v.getSerie()
    	            +" - "
    	            +v.getNumeroDocumento());

    	    row.createCell(3)
    	       .setCellValue(
    	            v.getCliente().getNombres());

    	    row.createCell(4)
    	       .setCellValue(
    	            v.getAsesor()
    	             .getUsuario()
    	             .getNombreCompleto());

    	    row.createCell(5)
    	       .setCellValue(v.getSubtotal());

    	    row.createCell(6)
    	       .setCellValue(v.getIgv());

    	    row.createCell(7)
    	       .setCellValue(v.getTotal());

    	    row.createCell(8)
    	       .setCellValue(v.getEstado());

    	}
    	
    	for(int i=0;i<9;i++){

    	    sheet.autoSizeColumn(i);

    	}
    	
    	workbook.write(response.getOutputStream());

    	workbook.close();

    }
    
    
    @GetMapping("/reportes/garantias")
    public String reporteGarantias(@RequestParam(required = false) LocalDate inicio, @RequestParam(required = false) LocalDate fin,@RequestParam(required = false) String estado, 
    @RequestParam(required = false) String garantiaExtendida,Model model){

        model.addAttribute("inicio", inicio);
        model.addAttribute("fin", fin);
        model.addAttribute("estado", estado);
        model.addAttribute("extendida", garantiaExtendida);

        model.addAttribute(
                "garantias",
                garantiaService.reporteGarantias(
                        inicio,
                        fin,
                        garantiaExtendida));

        model.addAttribute(
                "totalGarantias",
                garantiaService.totalGarantias(
                        inicio,
                        fin,
                        garantiaExtendida));

        model.addAttribute(
                "vigentes",
                garantiaService.totalVigentes(
                        inicio,
                        fin,
                        garantiaExtendida));

        model.addAttribute(
                "vencidas",
                garantiaService.totalVencidas(
                        inicio,
                        fin,
                        garantiaExtendida));

        model.addAttribute(
                "extendidas",
                garantiaService.totalConGarantiaExtendida(
                        inicio,
                        fin));

        model.addAttribute(
                "promedioGarantia",
                garantiaService.promedioGarantia(
                        inicio,
                        fin));

        return "reportes/garantias";
    }
    
    @GetMapping("/reportes/garantias/pdf")
    public void exportarPDFGarantias(
            @RequestParam(required = false) LocalDate inicio,
            @RequestParam(required = false) LocalDate fin,
            @RequestParam(required = false) String garantiaExtendida,
            HttpServletResponse response) throws Exception {

        List<Garantia> garantias =
                garantiaService.reporteGarantias(
                        inicio,
                        fin,
                        garantiaExtendida);

        Long totalGarantias =
                garantiaService.totalGarantias(
                        inicio,
                        fin,
                        garantiaExtendida);

        Long conExtendida =
                garantiaService.totalConGarantiaExtendida(
                        inicio,
                        fin);

        Double promedio =
                garantiaService.promedioGarantia(
                        inicio,
                        fin);

        response.setContentType("application/pdf");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=ReporteGarantias.pdf");

        Document documento =
                new Document(PageSize.A4.rotate());

        PdfWriter.getInstance(
                documento,
                response.getOutputStream());

        documento.open();

        Font titulo =
                new Font(
                        Font.FontFamily.HELVETICA,
                        20,
                        Font.BOLD);

        Font negrita =
                new Font(
                        Font.FontFamily.HELVETICA,
                        11,
                        Font.BOLD);

        Paragraph p1 =
                new Paragraph(
                        "HIRAOKA",
                        titulo);

        p1.setAlignment(Element.ALIGN_CENTER);

        documento.add(p1);

        documento.add(new Paragraph(" "));

        Paragraph p2 =
                new Paragraph(
                        "REPORTE GENERAL DE GARANTÍAS",
                        negrita);

        p2.setAlignment(Element.ALIGN_CENTER);

        documento.add(p2);

        documento.add(new Paragraph(" "));

        documento.add(new Paragraph(
                "Fecha de generación : " + LocalDate.now()));

        documento.add(new Paragraph(
                "Desde : " + (inicio == null ? "TODAS" : inicio)));

        documento.add(new Paragraph(
                "Hasta : " + (fin == null ? "TODAS" : fin)));

        documento.add(new Paragraph(
                "Garantía Extendida : "
                        + (garantiaExtendida == null
                        ? "TODAS"
                        : garantiaExtendida)));

        documento.add(new Paragraph(" "));

        //=====================
        // RESUMEN
        //=====================

        PdfPTable resumen = new PdfPTable(5);

        resumen.setWidthPercentage(100);

        resumen.setSpacingBefore(10);

        resumen.setSpacingAfter(20);

        resumen.setWidths(new float[]{2,2,2,2,2});

        PdfPCell c1 =
                new PdfPCell(
                        new Phrase("Total Garantías\n" + totalGarantias));

        c1.setHorizontalAlignment(Element.ALIGN_CENTER);

        PdfPCell c2 =
                new PdfPCell(
                        new Phrase("Con Garantía Ext.\n" + conExtendida));

        c2.setHorizontalAlignment(Element.ALIGN_CENTER);

        PdfPCell c3 =
                new PdfPCell(
                        new Phrase("Promedio\n"
                                + String.format("%.2f", promedio)
                                + " meses"));

        c3.setHorizontalAlignment(Element.ALIGN_CENTER);

        resumen.addCell(c1);
        resumen.addCell(c2);
        resumen.addCell(c3);

        documento.add(resumen);

        //=====================
        // TABLA
        //=====================

        PdfPTable tabla = new PdfPTable(10);

        tabla.setWidthPercentage(100);

        tabla.setWidths(new float[]{
                0.7f,
                1.5f,
                1.3f,
                2.2f,
                2.6f,
                1.2f,
                1.2f,
                1.2f,
                0.8f,
                1.2f
        });

        tabla.addCell(encabezado("N°"));
        tabla.addCell(encabezado("Código"));
        tabla.addCell(encabezado("Fecha"));
        tabla.addCell(encabezado("Cliente"));
        tabla.addCell(encabezado("Producto"));
        tabla.addCell(encabezado("Base"));
        tabla.addCell(encabezado("Ext."));
        tabla.addCell(encabezado("Total"));
        tabla.addCell(encabezado("Vence"));
        tabla.addCell(encabezado("Estado"));

        int contador = 1;

        for(Garantia g : garantias){

            tabla.addCell(String.valueOf(contador++));

            tabla.addCell(g.getCodigo());

            tabla.addCell(
                    g.getFechaSolicitud().toString());

            tabla.addCell(
                    g.getDetalleVenta()
                     .getVenta()
                     .getCliente()
                     .getNombres()
                    + " "
                    + g.getDetalleVenta()
                       .getVenta()
                       .getCliente()
                       .getApellidos());

            tabla.addCell(
                    g.getDetalleVenta()
                     .getProducto()
                     .getNombre());

            int base =
                    g.getDetalleVenta()
                     .getProducto()
                     .getGarantiaMeses();

            int ext =
                    g.getDetalleVenta()
                     .getGarantiaExtendidaMeses();

            tabla.addCell(base + " meses");

            tabla.addCell(ext + " meses");

            tabla.addCell((base + ext) + " meses");

            tabla.addCell(
                    g.getFechaVencimiento().toString());

            tabla.addCell(g.getEstado());

        }

        documento.add(tabla);

        documento.close();

    }
    
    @GetMapping("/reportes/garantias/excel")
    public void exportarExcelGarantias(

            @RequestParam(required = false) LocalDate inicio,
            @RequestParam(required = false) LocalDate fin,
            @RequestParam(required = false) String garantiaExtendida,

            HttpServletResponse response) throws Exception {

        List<Garantia> garantias =
                garantiaService.reporteGarantias(
                        inicio,
                        fin,
                        garantiaExtendida);

        response.setContentType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

        response.setHeader(
                "Content-Disposition",
                "attachment; filename=ReporteGarantias.xlsx");

        Workbook workbook = new XSSFWorkbook();

        Sheet sheet =
                workbook.createSheet("Reporte Garantias");

        //==========================
        // TITULO
        //==========================

        Row titulo = sheet.createRow(0);

        titulo.createCell(0)
              .setCellValue("REPORTE GENERAL DE GARANTÍAS");

        //==========================
        // CABECERA
        //==========================

        Row cabecera = sheet.createRow(2);

        cabecera.createCell(0).setCellValue("N°");
        cabecera.createCell(1).setCellValue("Código");
        cabecera.createCell(2).setCellValue("Fecha Registro");
        cabecera.createCell(3).setCellValue("Cliente");
        cabecera.createCell(4).setCellValue("Producto");
        cabecera.createCell(5).setCellValue("Garantía Base");
        cabecera.createCell(6).setCellValue("Garantía Ext.");
        cabecera.createCell(7).setCellValue("Garantía Total");
        cabecera.createCell(8).setCellValue("Vence");
        cabecera.createCell(9).setCellValue("Extendida");
        cabecera.createCell(10).setCellValue("Estado");

        //==========================
        // DATOS
        //==========================

        int fila = 3;
        int numero = 1;

        for (Garantia g : garantias) {

            Row row = sheet.createRow(fila++);

            row.createCell(0).setCellValue(numero++);

            row.createCell(1)
               .setCellValue(g.getCodigo());

            row.createCell(2)
               .setCellValue(g.getFechaSolicitud().toString());

            row.createCell(3)
            .setCellValue(
                 g.getDetalleVenta()
                  .getVenta()
                  .getCliente()
                  .getNombres()
                 + " "
                 + g.getDetalleVenta()
                    .getVenta()
                    .getCliente()
                    .getApellidos());

            row.createCell(4)
               .setCellValue(
                    g.getDetalleVenta()
                     .getProducto()
                     .getNombre());

            int base =
                    g.getDetalleVenta()
                     .getProducto()
                     .getGarantiaMeses();

            int ext =
                    g.getDetalleVenta()
                     .getGarantiaExtendidaMeses();

            row.createCell(5)
               .setCellValue(base + " meses");

            row.createCell(6)
               .setCellValue(ext + " meses");

            row.createCell(7)
               .setCellValue((base + ext) + " meses");

            row.createCell(8)
               .setCellValue(g.getFechaVencimiento().toString());

            row.createCell(9)
               .setCellValue(ext > 0 ? "Sí" : "No");

            row.createCell(10)
               .setCellValue(g.getEstado());
        }

        //==========================
        // AJUSTAR COLUMNAS
        //==========================

        for (int i = 0; i <= 10; i++) {

            sheet.autoSizeColumn(i);

        }

        workbook.write(response.getOutputStream());

        workbook.close();
    }
    
    

}