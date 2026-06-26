package com.proyecto.controller;

import com.proyecto.model.Pedido;
import com.proyecto.model.Usuario;
import com.proyecto.service.PedidoService;
import com.proyecto.service.UsuarioService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/mozo")
@PreAuthorize("hasRole('MOZO')")
public class MozoController {

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private UsuarioService usuarioService;

    // Ver solo sus pedidos
    @GetMapping("/pedidos")
    public String verPedidos(Authentication authentication, Model model) {

        System.out.println("Usuario logueado: " + authentication.getName());

        Usuario mozo = usuarioService.findByEmail(authentication.getName());

        model.addAttribute("pedidos", pedidoService.findByMozo(mozo));

        return "mozo/pedidos";
    }
    // Crear pedido
    @PostMapping("/crear")
    public String crearPedido(@ModelAttribute Pedido pedido,
                               Authentication authentication) {

        Usuario mozo = usuarioService.findByEmail(authentication.getName());

        pedidoService.crearPedido(pedido, mozo);

        return "redirect:/mozo/pedidos";
    }

    // Enviar pedido a cocina
    @PostMapping("/enviar/{id}")
    public String enviarACocina(@PathVariable Integer id,
                                Authentication authentication) {

        Usuario mozo = usuarioService.findByEmail(authentication.getName());
        Pedido pedido = pedidoService.findById(id);

        if (!pedido.getMozo().getId().equals(mozo.getId())) {
            throw new RuntimeException("No autorizado");
        }

        pedidoService.cambiarEstado(id, Pedido.EstadoPedido.CONFIRMADO);

        return "redirect:/mozo/pedidos";
    }
    // Cobrar pedido (solo si está LISTO)
    @PostMapping("/cobrar/{id}")
    public String cobrar(@PathVariable Integer id,
                         Authentication authentication) {

        Usuario mozo = usuarioService.findByEmail(authentication.getName());
        Pedido pedido = pedidoService.findById(id);

        // Validar que el pedido pertenece al mozo
        if (!pedido.getMozo().getId().equals(mozo.getId())) {
            throw new RuntimeException("No autorizado");
        }

        // Validar que esté LISTO
        if (!pedido.getEstado().equals(Pedido.EstadoPedido.LISTO)) {
            throw new RuntimeException("El pedido no está listo");
        }

        pedidoService.cambiarEstado(id, Pedido.EstadoPedido.ENTREGADO);

        return "redirect:/mozo/pedidos";
    }

	public PedidoService getPedidoService() {
		return pedidoService;
	}

	public void setPedidoService(PedidoService pedidoService) {
		this.pedidoService = pedidoService;
	}

	public UsuarioService getUsuarioService() {
		return usuarioService;
	}

	public void setUsuarioService(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}
}
