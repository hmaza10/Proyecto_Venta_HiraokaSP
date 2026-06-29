package com.venta.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.venta.entity.Cliente;
import java.util.List;

public interface ClienteRepository extends JpaRepository<Cliente, Integer>{

	Cliente findByDni(String dni);
}
