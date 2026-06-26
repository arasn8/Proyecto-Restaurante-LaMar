package com.proyecto.controller;

import com.proyecto.model.Cliente;
import com.proyecto.model.DetallePedido;
import com.proyecto.model.Pedido;
import com.proyecto.model.Producto;
import com.proyecto.model.Usuario;
import com.proyecto.service.ClienteService;
import com.proyecto.service.DetallePedidoService;
import com.proyecto.service.PedidoService;
import com.proyecto.service.ProductoService;
import com.proyecto.service.UsuarioService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.ui.Model;

@Controller

@RequestMapping("/home/cliente")
public class ClienteHomeController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private PedidoService pedidoService;
    
    @Autowired
    private ProductoService productoService;
    
    @Autowired
    private DetallePedidoService detallePedidoService;

    @PostMapping("/pedido/crear")
    public String crearPedido(
            @RequestParam String tipo,
            @RequestParam(required = false) String direccionEntrega,
            @RequestParam(required = false) String telefonoEntrega,
            @RequestParam(required = false) Integer cantidadPersonas,
            @RequestParam(required = false) String fechaReserva,
            @RequestParam List<Integer> productoIds,
            @RequestParam List<Integer> cantidades,
            @AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails userDetails
    ) {

        Usuario usuario = usuarioService.obtenerUsuarioPorEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Cliente cliente = clienteService.buscarPorUsuario(usuario);

        Pedido pedido = new Pedido();
        pedido.setFecha(LocalDateTime.now());
        pedido.setCliente(cliente);
        pedido.setTipo(Pedido.TipoPedido.valueOf(tipo));
        pedido.setEstado(Pedido.EstadoPedido.CONFIRMADO);

        if (pedido.getTipo() == Pedido.TipoPedido.DELIVERY) {
            pedido.setDireccionEntrega(direccionEntrega);
            pedido.setTelefonoEntrega(telefonoEntrega);
        }

        if (pedido.getTipo() == Pedido.TipoPedido.MESA) {
            pedido.setCantidadPersonas(cantidadPersonas);

            if (fechaReserva != null && !fechaReserva.isEmpty()) {
                pedido.setFechaReserva(LocalDateTime.parse(fechaReserva));
                pedido.setEstado(Pedido.EstadoPedido.RESERVA_MESA);
            }
        }

        pedido.setTotal(0.0);
        Pedido pedidoGuardado = pedidoService.guardarPedido(pedido);

        double total = 0.0;

        for (int i = 0; i < productoIds.size(); i++) {

            Integer cantidad = cantidades.get(i);

            if (cantidad != null && cantidad > 0) {

                Producto producto = productoService
                        .obtenerProductoPorId(productoIds.get(i))
                        .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

                double subtotal = producto.getPrecio() * cantidad;

                DetallePedido detalle = new DetallePedido();
                detalle.setPedido(pedidoGuardado);
                detalle.setProducto(producto);
                detalle.setCantidad(cantidad);
                detalle.setSubtotal(subtotal);

                detallePedidoService.guardarDetalle(detalle);

                total += subtotal;
            }
        }

        pedidoGuardado.setTotal(total);
        pedidoService.guardarPedido(pedidoGuardado);

        return "redirect:/home/cliente/mis-pedidos";
    }
    @GetMapping("/mis-pedidos")
    public String verMisPedidos(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails userDetails,
            Model model) {

        Usuario usuario = usuarioService.obtenerUsuarioPorEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Cliente cliente = clienteService.buscarPorUsuario(usuario);

        model.addAttribute("pedidos", pedidoService.findByCliente(cliente));

        return "cliente/mis-pedidos";
    }
    
    @PostMapping("/cancelar/{id}")
    public String cancelarPedido(@PathVariable Integer id,
            @AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails userDetails) {

        Usuario usuario = usuarioService.obtenerUsuarioPorEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Cliente cliente = clienteService.buscarPorUsuario(usuario);

        Pedido pedido = pedidoService.findById(id);

        // Validar que el pedido pertenece al cliente
        if (!pedido.getCliente().getId().equals(cliente.getId())) {
            throw new RuntimeException("No autorizado");
        }

        pedidoService.cambiarEstado(id, Pedido.EstadoPedido.CANCELADO);

        return "redirect:/home/cliente/mis-pedidos";
    }
    @PostMapping("/eliminar/{id}")
    public String eliminarPedido(@PathVariable Integer id,
            @AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails userDetails) {

        Usuario usuario = usuarioService.obtenerUsuarioPorEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Cliente cliente = clienteService.buscarPorUsuario(usuario);

        Pedido pedido = pedidoService.findById(id);

        if (!pedido.getCliente().getId().equals(cliente.getId())) {
            throw new RuntimeException("No autorizado");
        }

        pedidoService.eliminarPedido(id);

        return "redirect:/home/cliente/mis-pedidos";
    }
   
}
