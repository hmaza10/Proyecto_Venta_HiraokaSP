package com.venta.service;

import java.util.List;

import com.venta.entity.Diagnostico;

public interface DiagnosticoService {

    List<Diagnostico> listarDiagnosticos();

    Diagnostico buscarDiagnostico(Integer idDiagnostico);

    Diagnostico registrarDiagnostico(Diagnostico diagnostico);

}