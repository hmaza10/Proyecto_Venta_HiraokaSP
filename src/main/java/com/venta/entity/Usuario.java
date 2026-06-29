package com.venta.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "TB_USUARIO")
public class Usuario {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
@Column(name = "id_usuario")
private int idUsuario;
@Column(name = "usuario")
private String usuario;
@Column(name = "clave")
private String clave;
@Column(name = "nombre_completo")
private String nombreCompleto;
@Column(name = "rol")
private String rol;
@Column(name = "estado")
private String estado;


public Usuario() {

}

public int getIdUsuario() {
	return idUsuario;
}

public void setIdUsuario(int idUsuario) {
	this.idUsuario = idUsuario;
}

public String getUsuario() {
	return usuario;
}

public void setUsuario(String usuario) {
	this.usuario = usuario;
}

public String getClave() {
	return clave;
}

public void setClave(String clave) {
	this.clave = clave;
}

public String getNombreCompleto() {
	return nombreCompleto;
}

public void setNombreCompleto(String nombreCompleto) {
	this.nombreCompleto = nombreCompleto;
}

public String getRol() {
	return rol;
}

public void setRol(String rol) {
	this.rol = rol;
}

public String getEstado() {
	return estado;
}

public void setEstado(String estado) {
	this.estado = estado;
}




}
