package com.venta.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "TB_ASESOR_VENTAS")
public class AsesorVentas {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
@Column(name = "id_asesor")
private int idAsesor;
@Column(name = "nombres")
private String nombres;
@Column(name = "apellidos")
private String apellidos;
@Column(name = "dni")
private String dni;
@Column(name = "telefono")
private String telefono;
@Column(name = "correo")
private String correo;

@OneToOne
@JoinColumn(name = "id_usuario")
private Usuario usuario;

public AsesorVentas() {
	
}

public int getIdAsesor() {
	return idAsesor;
}

public void setIdAsesor(int idAsesor) {
	this.idAsesor = idAsesor;
}

public String getNombres() {
	return nombres;
}

public void setNombres(String nombres) {
	this.nombres = nombres;
}

public String getApellidos() {
	return apellidos;
}

public void setApellidos(String apellidos) {
	this.apellidos = apellidos;
}

public String getDni() {
	return dni;
}

public void setDni(String dni) {
	this.dni = dni;
}

public String getTelefono() {
	return telefono;
}

public void setTelefono(String telefono) {
	this.telefono = telefono;
}

public String getCorreo() {
	return correo;
}

public void setCorreo(String correo) {
	this.correo = correo;
}

public Usuario getUsuario() {
	return usuario;
}

public void setUsuario(Usuario usuario) {
	this.usuario = usuario;
}



}
