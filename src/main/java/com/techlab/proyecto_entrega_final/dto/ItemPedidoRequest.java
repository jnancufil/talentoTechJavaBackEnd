package com.techlab.proyecto_entrega_final.dto;

public class ItemPedidoRequest {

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
