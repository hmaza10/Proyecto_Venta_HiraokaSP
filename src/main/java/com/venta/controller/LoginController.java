package com.venta.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.venta.entity.Usuario;
import com.venta.service.UsuarioService;

import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

	 @Autowired
	    private UsuarioService usuarioService;

	    @GetMapping("/")
	    public String login() {

	        return "login";

	    }

	    @PostMapping("/login")
	    public String ingresar(@RequestParam String usuario,@RequestParam String clave,HttpSession session,Model model) {

	        Usuario usu = usuarioService.login(usuario,clave);

	        if(usu != null) {
	            session.setAttribute("usuarioLogueado",usu);
	            return "redirect:/inicio/inicioAsesor";

	        }

	        model.addAttribute("mensaje","Usuario o contraseña incorrectos");
	        return "login";
	    }

	    @GetMapping("/logout")
	    public String cerrarSesion(HttpSession session) {

	        session.invalidate();
	        return "redirect:/";

	    }

	
	
}
