package com.proyecto.repository;

import com.proyecto.model.Cliente;
import com.proyecto.model.Pedido;
import com.proyecto.model.Usuario;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {
	List<Pedido> findByMozo(Usuario mozo);
	List<Pedido> findByEstado(Pedido.EstadoPedido estado);
	List<Pedido> findByCliente(Cliente cliente);
	@Query("""
		       SELECT DISTINCT p FROM Pedido p
		       LEFT JOIN FETCH p.detalles d
		       LEFT JOIN FETCH d.producto
		       WHERE p.cliente = :cliente
		       """)
		List<Pedido> findByClienteConDetalles(@Param("cliente") Cliente cliente);
	List<Pedido> findByEstadoIn(List<Pedido.EstadoPedido> estados);
	
	
}


