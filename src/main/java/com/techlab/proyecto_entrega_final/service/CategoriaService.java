package com.techlab.proyecto_entrega_final.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.techlab.proyecto_entrega_final.model.Categoria;
import com.techlab.proyecto_entrega_final.repositorios.CategoriaRepository;

@Service
public class CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaService(CategoriaRepository repository) {
        this.repository = repository;
    }

    // GET /categorias
    public List<Categoria> listarTodas() {
        return repository.findAll();
    }
}
