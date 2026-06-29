package com.venta.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "TB_PRODUCTO")
public class Producto {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
@Column(name = "id_producto")
private int idProducto;
@Column(name = "codigo")
private String codigo;
@Column(name = "nombre")
private String nombre;
@Column(name = "descripcion")
private String descripcion;
@Column(name = "precio")
private double precio;
@Column(name = "stock")
private int stock;
@Column(name = "garantia_meses")
private int garantiaMeses;
@Column(name = "estado")
private String estado;

public Producto() {
	
}

public int getIdProducto() {
	return idProducto;
}

public void setIdProducto(int idProducto) {
	this.idProducto = idProducto;
}

public String getCodigo() {
	return codigo;
}

public void setCodigo(String codigo) {
	this.codigo = codigo;
}

public String getNombre() {
	return nombre;
}

public void setNombre(String nombre) {
	this.nombre = nombre;
}

public String getDescripcion() {
	return descripcion;
}

public void setDescripcion(String descripcion) {
	this.descripcion = descripcion;
}

public double getPrecio() {
	return precio;
}

public void setPrecio(double precio) {
	this.precio = precio;
}

public int getStock() {
	return stock;
}


public int getGarantiaMeses() {
	return garantiaMeses;
}

public void setGarantiaMeses(int garantiaMeses) {
	this.garantiaMeses = garantiaMeses;
}

public void setStock(int stock) {
	this.stock = stock;
}

public String getEstado() {
	return estado;
}

public void setEstado(String estado) {
	this.estado = estado;
}


}
