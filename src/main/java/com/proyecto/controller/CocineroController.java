package com.proyecto.controller;

import com.proyecto.model.Pedido;
import com.proyecto.service.PedidoService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/cocina")
@PreAuthorize("hasRole('COCINERO')")
public class CocineroController {

    @Autowired
    private PedidoService pedidoService;

    // Vista principal de cocina
    @GetMapping("/pedidos")
    public String verPedidos(Model model) {

        model.addAttribute("pedidos",
                pedidoService.listarPedidosCocina());

        return "cocina/pedidos";
    }

    // Marcar pedido como EN_PROCESO
    @PostMapping("/proceso/{id}")
    public String marcarEnProceso(@PathVariable Integer id) {

        pedidoService.cambiarEstado(id, Pedido.EstadoPedido.EN_PROCESO);

        return "redirect:/cocina/pedidos";
    }

    // Marcar pedido como LISTO
    @PostMapping("/listo/{id}")
    public String marcarComoListo(@PathVariable Integer id) {

        pedidoService.cambiarEstado(id, Pedido.EstadoPedido.LISTO);

        return "redirect:/cocina/pedidos";
    }

    // Redirección cuando entran a /cocina
    @GetMapping
    public String redireccionPrincipal() {
        return "redirect:/cocina/pedidos";
    }
}