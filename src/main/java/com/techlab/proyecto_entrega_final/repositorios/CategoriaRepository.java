package com.techlab.proyecto_entrega_final.repositorios;

import org.springframework.data.jpa.repository.JpaRepository;

import com.techlab.proyecto_entrega_final.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {
}