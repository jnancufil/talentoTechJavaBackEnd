package com.techlab.proyecto_entrega_final.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class PedidoResponse {

    private Long id;
    private LocalDateTime fecha;
    private BigDecimal total;
    private List<ItemPedidoResponse> items;

    public PedidoResponse() {
    }

    public PedidoResponse(Long id, LocalDateTime fecha, BigDecimal total, List<ItemPedidoResponse> items) {
        this.id = id;
        this.fecha = fecha;
        this.total = total;
        this.items = items;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public List<ItemPedidoResponse> getItems() {
        return items;
    }

    public void setItems(List<ItemPedidoResponse> items) {
        this.items = items;
    }
}
