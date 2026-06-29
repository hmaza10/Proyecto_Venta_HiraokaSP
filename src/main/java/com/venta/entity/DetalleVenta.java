package com.venta.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "TB_DETALLE_VENTA")
public class DetalleVenta {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
@Column(name = "id_detalle")
private int idDetalle;
@Column(name = "cantidad")
private int cantidad;
@Column(name = "precio_unitario")
private double precioUnitario;
@Column(name = "subtotal")
private double subtotal;
@Column(name="garantia_extendida_meses")
private int garantiaExtendidaMeses;
@Column(name="costo_garantia")
private double costoGarantia;

@ManyToOne
@JoinColumn(name = "id_venta")
private Venta venta;

@ManyToOne
@JoinColumn(name = "id_producto")
private Producto producto;



public DetalleVenta() {
	
}

public int getIdDetalle() {
	return idDetalle;
}

public void setIdDetalle(int idDetalle) {
	this.idDetalle = idDetalle;
}

public int getCantidad() {
	return cantidad;
}

public void setCantidad(int cantidad) {
	this.cantidad = cantidad;
}

public double getPrecioUnitario() {
	return precioUnitario;
}

public void setPrecioUnitario(double precioUnitario) {
	this.precioUnitario = precioUnitario;
}

public double getSubtotal() {
	return subtotal;
}

public void setSubtotal(double subtotal) {
	this.subtotal = subtotal;
}

public int getGarantiaExtendidaMeses() {
	return garantiaExtendidaMeses;
}

public void setGarantiaExtendidaMeses(int garantiaExtendidaMeses) {
	this.garantiaExtendidaMeses = garantiaExtendidaMeses;
}

public double getCostoGarantia() {
	return costoGarantia;
}

public void setCostoGarantia(double costoGarantia) {
	this.costoGarantia = costoGarantia;
}

public Venta getVenta() {
	return venta;
}

public void setVenta(Venta venta) {
	this.venta = venta;
}

public Producto getProducto() {
	return producto;
}

public void setProducto(Producto producto) {
	this.producto = producto;
}



}
