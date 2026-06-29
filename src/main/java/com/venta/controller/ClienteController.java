package com.venta.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

import com.venta.entity.Cliente;
import com.venta.repository.ClienteRepository;
import com.venta.service.ClienteService;

@Controller
@RequestMapping("/cliente")
public class ClienteController {

	 @Autowired
	 private ClienteRepository clienteRepository;

	 @GetMapping("/buscar")
	 @ResponseBody
	 public Cliente buscarCliente(@RequestParam String dni){

	     return clienteRepository.findByDni(dni);
	 }
}
