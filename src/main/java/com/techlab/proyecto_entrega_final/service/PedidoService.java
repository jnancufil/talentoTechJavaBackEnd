package com.techlab.proyecto_entrega_final.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.techlab.proyecto_entrega_final.excepciones.RecursoNoEncontradoException;
import com.techlab.proyecto_entrega_final.model.Pedido;
import com.techlab.proyecto_entrega_final.model.Producto;
import com.techlab.proyecto_entrega_final.model.itemPedido;
import com.techlab.proyecto_entrega_final.repositorios.PedidoRepository;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoService productoService;

    public PedidoService(PedidoRepository pedidoRepository, ProductoService productoService) {
        this.pedidoRepository = pedidoRepository;
        this.productoService = productoService;
    }

    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    public Pedido obtenerPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró un pedido con el id " + id));
    }

    @Transactional
    public Pedido crearPedido(List<ItemPedidoRequest> itemsSolicitados) {
        if (itemsSolicitados == null || itemsSolicitados.isEmpty()) {
            throw new IllegalArgumentException("El pedido debe tener al menos un producto.");
        }

        // Primero se valida y se arma el pedido en memoria (verifica existencia y stock)
        Pedido pedido = new Pedido();
        List<itemPedido> items = new ArrayList<>();

        for (ItemPedidoRequest solicitud : itemsSolicitados) {
            if (solicitud == null) {
                throw new IllegalArgumentException("El item del pedido no puede ser nulo.");
            }
            Producto producto = productoService.obtenerPorId(solicitud.getProductoId());
            itemPedido item = new itemPedido(producto, solicitud.getCantidad());
            items.add(item);
            pedido.agregarItem(item);
        }

        // Si todo es válido, se descuenta stock y se persiste el pedido
        for (itemPedido item : items) {
            item.disminuirStock();
        }
        pedido.recalcularTotal();

        return pedidoRepository.save(pedido);
    }

    // DTO simple para recibir los items del pedido en el JSON
    public static class ItemPedidoRequest {
        private int productoId;
        private int cantidad;

        public ItemPedidoRequest() {
        }

        public int getProductoId() {
            return productoId;
        }

        public void setProductoId(int productoId) {
            this.productoId = productoId;
        }

        public int getCantidad() {
            return cantidad;
        }

        public void setCantidad(int cantidad) {
            this.cantidad = cantidad;
        }
    }
}
