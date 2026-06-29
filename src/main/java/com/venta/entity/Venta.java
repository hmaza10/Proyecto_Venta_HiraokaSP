package com.venta.entity;

import java.time.LocalDate;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "TB_VENTA")
public class Venta {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
@Column(name = "id_venta")
private int idVenta;
@Column(name = "fecha_venta")
private LocalDate fechaVenta;
@Column(name = "subtotal")
private double subtotal;
@Column(name = "igv")
private double igv;
@Column(name = "total")
private double total;
@Column(name = "tipo_documento")
private String tipoDocumento;
@Column(name = "serie")
private String serie;
@Column(name = "numero_documento")
private String numeroDocumento;
@Column(name = "fecha_emision")
private LocalDate fechaEmision;
@Column(name = "fecha_vencimiento")
private LocalDate fechaVencimiento;
@Column(name = "tipo_entrega")
private String tipoEntrega;
@Column(name = "direccion_entrega")
private String direccionEntrega;
@Column(name = "referencia_entrega")
private String referenciaEntrega;
@Column(name="telefono_entrega")
private String telefonoEntrega;
@Column(name = "observaciones")
private String observaciones;

@OneToOne(mappedBy = "venta", cascade = CascadeType.ALL)
private Pago pago;

@ManyToOne
@JoinColumn(name = "id_cliente")
private Cliente cliente;

@ManyToOne
@JoinColumn(name = "id_asesor")
private AsesorVentas asesor;

@Column(name = "estado")
private String estado;

public Venta() {
	
}

public int getIdVenta() {
	return idVenta;
}

public void setIdVenta(int idVenta) {
	this.idVenta = idVenta;
}

public LocalDate getFechaVenta() {
	return fechaVenta;
}

public void setFechaVenta(LocalDate fechaVenta) {
	this.fechaVenta = fechaVenta;
}

public double getSubtotal() {
	return subtotal;
}

public void setSubtotal(double subtotal) {
	this.subtotal = subtotal;
}

public double getIgv() {
	return igv;
}

public void setIgv(double igv) {
	this.igv = igv;
}

public double getTotal() {
	return total;
}

public void setTotal(double total) {
	this.total = total;
}

public Cliente getCliente() {
	return cliente;
}

public void setCliente(Cliente cliente) {
	this.cliente = cliente;
}

public AsesorVentas getAsesor() {
	return asesor;
}

public void setAsesor(AsesorVentas asesor) {
	this.asesor = asesor;
}

public String getTipoDocumento() {
	return tipoDocumento;
}

public void setTipoDocumento(String tipoDocumento) {
	this.tipoDocumento = tipoDocumento;
}

public String getSerie() {
	return serie;
}

public void setSerie(String serie) {
	this.serie = serie;
}

public String getNumeroDocumento() {
	return numeroDocumento;
}

public void setNumeroDocumento(String numeroDocumento) {
	this.numeroDocumento = numeroDocumento;
}

public LocalDate getFechaEmision() {
	return fechaEmision;
}

public void setFechaEmision(LocalDate fechaEmision) {
	this.fechaEmision = fechaEmision;
}

public LocalDate getFechaVencimiento() {
	return fechaVencimiento;
}

public void setFechaVencimiento(LocalDate fechaVencimiento) {
	this.fechaVencimiento = fechaVencimiento;
}

public String getTipoEntrega() {
	return tipoEntrega;
}

public void setTipoEntrega(String tipoEntrega) {
	this.tipoEntrega = tipoEntrega;
}

public String getDireccionEntrega() {
	return direccionEntrega;
}

public void setDireccionEntrega(String direccionEntrega) {
	this.direccionEntrega = direccionEntrega;
}

public String getReferenciaEntrega() {
	return referenciaEntrega;
}

public void setReferenciaEntrega(String referenciaEntrega) {
	this.referenciaEntrega = referenciaEntrega;
}


public String getTelefonoEntrega() {
	return telefonoEntrega;
}

public void setTelefonoEntrega(String telefonoEntrega) {
	this.telefonoEntrega = telefonoEntrega;
}

public String getObservaciones() {
	return observaciones;
}

public void setObservaciones(String observaciones) {
	this.observaciones = observaciones;
}

public Pago getPago() {
	return pago;
}

public void setPago(Pago pago) {
	this.pago = pago;
}

public String getEstado() {
	return estado;
}

public void setEstado(String estado) {
	this.estado = estado;
}




}