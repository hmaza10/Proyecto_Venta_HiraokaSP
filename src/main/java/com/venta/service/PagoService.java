package com.venta.service;

import java.util.List;

import com.venta.entity.Pago;

public interface PagoService {

	List<Pago> listar();

    Pago buscar(int id);

    Pago guardar(Pago pago);

    void eliminar(int id);
	
}
