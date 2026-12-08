package com.techlab.proyecto_entrega_final.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.techlab.proyecto_entrega_final.model.Pedido;
import com.techlab.proyecto_entrega_final.service.PedidoService;
import com.techlab.proyecto_entrega_final.service.PedidoService.ItemPedidoRequest;

@RestController
@RequestMapping("/pedidos")
@CrossOrigin(origins = "http://127.0.0.1:5500")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // GET /pedidos -> lista de pedidos con sus items y total
    @GetMapping
    public ResponseEntity<List<Pedido>> listar() {
        return ResponseEntity.ok(pedidoService.listarTodos());
    }

    // GET /pedidos/{id} -> un pedido por id
    @GetMapping("/{id}")
    public ResponseEntity<Pedido> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.obtenerPorId(id));
    }

    // POST /pedidos -> crea un pedido
    // Body esperado:
    // { "items": [ { "productoId": 1, "cantidad": 2 }, ... ] }
    @PostMapping
    public ResponseEntity<Pedido> crear(@RequestBody CrearPedidoRequest request) {
        List<ItemPedidoRequest> items = request != null ? request.getItems() : null;
        Pedido nuevo = pedidoService.crearPedido(items);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    // DTO de entrada para el body del POST /pedidos
    public static class CrearPedidoRequest {
        private List<ItemPedidoRequest> items;

        public CrearPedidoRequest() {
        }

        public List<ItemPedidoRequest> getItems() {
            return items;
        }

        public void setItems(List<ItemPedidoRequest> items) {
            this.items = items;
        }
    }
}
