package com.venta.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.venta.entity.Pago;
import com.venta.repository.PagoRepository;

@Service
public class PagoServicelmpl implements PagoService{

    @Autowired
    private PagoRepository repo;

    @Override
    public List<Pago> listar() {
        return repo.findAll();
    }

    @Override
    public Pago buscar(int id) {
        return repo.findById(id).orElse(null);
    }

    @Override
    public Pago guardar(Pago pago) {
        return repo.save(pago);
    }

    @Override
    public void eliminar(int id) {
        repo.deleteById(id);
    }

}