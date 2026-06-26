package com.proyecto.service;

import com.proyecto.model.Cliente;
import com.proyecto.model.DetallePedido;
import com.proyecto.model.Pedido;
import com.proyecto.model.Usuario;
import com.proyecto.repository.PedidoRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    public List<Pedido> listarPedidos() {
        return pedidoRepository.findAll();
    }

    public Pedido guardarPedido(Pedido pedido) {

        // 1Asignar fecha si no viene
        if (pedido.getFecha() == null) {
            pedido.setFecha(LocalDateTime.now());
        }

        // 2Asignar estado inicial si no viene
        if (pedido.getEstado() == null) {
            pedido.setEstado(Pedido.EstadoPedido.PENDIENTE);
        }

        // 3Vincular detalles con el pedido
        if (pedido.getDetalles() != null) {
            for (DetallePedido detalle : pedido.getDetalles()) {
                detalle.setPedido(pedido);
            }
        }

        return pedidoRepository.save(pedido);
    }

    public Optional<Pedido> obtenerPedidoPorId(Integer id) {
        return pedidoRepository.findById(id);
    }

    public void eliminarPedido(Integer id) {
        pedidoRepository.deleteById(id);
    }

    // Crear pedido (MOZO)
    public Pedido crearPedido(Pedido pedido, Usuario mozo) {
        pedido.setMozo(mozo);
        pedido.setEstado(Pedido.EstadoPedido.CONFIRMADO);
        pedido.setFecha(LocalDateTime.now());
        return pedidoRepository.save(pedido);
    }

    // Buscar pedidos por mozo
    public List<Pedido> findByMozo(Usuario mozo) {
        return pedidoRepository.findByMozo(mozo);
    }

    // Buscar pedidos por estado (ENUM)
    public List<Pedido> findByEstado(Pedido.EstadoPedido estado) {
        return pedidoRepository.findByEstado(estado);
    }

    // Cambiar estado del pedido
    public void cambiarEstado(Integer id, Pedido.EstadoPedido nuevoEstado) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));

        pedido.setEstado(nuevoEstado);
        pedidoRepository.save(pedido);
    }
    public Pedido findById(Integer id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));
    }
   
    public List<Pedido> findByCliente(Cliente cliente) {
        return pedidoRepository.findByClienteConDetalles(cliente);
    }
    //pedido cocina
    public List<Pedido> listarPedidosCocina() {
        return pedidoRepository.findByEstadoIn(
                List.of(
                    Pedido.EstadoPedido.CONFIRMADO,
                    Pedido.EstadoPedido.EN_PROCESO
               )
        );
    }
    
}

