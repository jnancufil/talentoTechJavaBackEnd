package com.techlab.proyecto_entrega_final.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.techlab.proyecto_entrega_final.dto.ItemPedidoRequest;
import com.techlab.proyecto_entrega_final.dto.ItemPedidoResponse;
import com.techlab.proyecto_entrega_final.dto.PedidoRequest;
import com.techlab.proyecto_entrega_final.dto.PedidoResponse;
import com.techlab.proyecto_entrega_final.dto.ProductoPedidoResponse;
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

    public List<PedidoResponse> listarTodos() {
        return pedidoRepository.findAll().stream()
                .map(this::mapearPedido)
                .collect(Collectors.toList());
    }

    public PedidoResponse obtenerPorId(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró un pedido con el id " + id));
        return mapearPedido(pedido);
    }

    @Transactional
    public PedidoResponse crearPedido(PedidoRequest request) {
        List<ItemPedidoRequest> itemsSolicitados = (request != null) ? request.getItems() : null;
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

        Pedido guardado = pedidoRepository.save(pedido);
        return mapearPedido(guardado);
    }

    private PedidoResponse mapearPedido(Pedido pedido) {
        List<ItemPedidoResponse> items = pedido.getItems().stream()
                .map(this::mapearItem)
                .collect(Collectors.toList());

        return new PedidoResponse(
                pedido.getId(),
                pedido.getFecha(),
                pedido.getTotal(),
                items);
    }

    private ItemPedidoResponse mapearItem(itemPedido item) {
        Producto producto = item.getProducto();
        ProductoPedidoResponse productoResponse = new ProductoPedidoResponse(
                producto.getId(),
                producto.getNombre());

        return new ItemPedidoResponse(
                item.getId(),
                productoResponse,
                item.getCantidadDeseada(),
                item.getPrecioUnitario(),
                item.getSubtotal());
    }
}
