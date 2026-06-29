package com.venta.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.venta.entity.Diagnostico;
import com.venta.repository.DiagnosticoRepository;

@Service
public class DiagnosticoServicelmpl implements DiagnosticoService {

    @Autowired
    private DiagnosticoRepository diagnosticoRepository;

    @Override
    public List<Diagnostico> listarDiagnosticos() {
        return diagnosticoRepository.findAll();
    }

    @Override
    public Diagnostico buscarDiagnostico(Integer idDiagnostico) {
        return diagnosticoRepository.findById(idDiagnostico).orElse(null);
    }

    @Override
    public Diagnostico registrarDiagnostico(Diagnostico diagnostico) {
        return diagnosticoRepository.save(diagnostico);
    }

}