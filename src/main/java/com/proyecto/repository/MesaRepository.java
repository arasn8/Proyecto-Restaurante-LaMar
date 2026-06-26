package com.proyecto.repository;

import com.proyecto.model.Mesa;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MesaRepository extends JpaRepository<Mesa, Integer> {
	Optional<Mesa> findByNumero(Integer numero);
	
}
