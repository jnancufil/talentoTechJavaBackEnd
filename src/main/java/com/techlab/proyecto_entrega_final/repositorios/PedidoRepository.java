package com.techlab.proyecto_entrega_final.repositorios;

import org.springframework.data.jpa.repository.JpaRepository;

import com.techlab.proyecto_entrega_final.model.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
}
