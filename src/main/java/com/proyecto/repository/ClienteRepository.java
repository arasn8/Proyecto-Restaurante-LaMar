package com.proyecto.repository;

import com.proyecto.model.Cliente;
import com.proyecto.model.Usuario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Integer> {
	Cliente findByUsuario(Usuario usuario);
}
