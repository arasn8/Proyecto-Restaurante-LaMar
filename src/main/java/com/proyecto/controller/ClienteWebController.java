package com.proyecto.controller;

import com.proyecto.model.Cliente;
import com.proyecto.model.Usuario;
import com.proyecto.service.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.proyecto.service.UsuarioService;
import com.proyecto.service.RolService;

@Controller
@RequestMapping("/web/cliente")
public class ClienteWebController {

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private RolService rolService;

    @Autowired
    private PasswordEncoder passwordEncoder; 

    @GetMapping("/nuevo")
    public String nuevoCliente(Model model) {
        model.addAttribute("cliente", new Cliente());
        return "cliente/form";
    }
    
    @PostMapping("/guardar")
    public String guardarCliente(
            @ModelAttribute Cliente cliente,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            RedirectAttributes redirectAttributes
    ) {

        if (!password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Las contraseñas no coinciden");
            return "redirect:/web/cliente/nuevo";
        }

        if (usuarioService.obtenerUsuarioPorEmail(cliente.getEmail()).isPresent()) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "El correo ya está registrado. Usa otro o inicia sesión."
            );
            return "redirect:/web/cliente/nuevo";
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(cliente.getNombre());
        usuario.setEmail(cliente.getEmail());
        usuario.setPassword(passwordEncoder.encode(password));

        
        usuario.setRol(rolService.buscarPorNombre("ROLE_CLIENTE"));

        usuarioService.guardarUsuario(usuario);

        
        cliente.setUsuario(usuario);

        clienteService.guardarCliente(cliente);

        redirectAttributes.addFlashAttribute(
                "success",
                "Cuenta creada correctamente. Inicia sesión."
        );

        return "redirect:/login";
    }
    

}

