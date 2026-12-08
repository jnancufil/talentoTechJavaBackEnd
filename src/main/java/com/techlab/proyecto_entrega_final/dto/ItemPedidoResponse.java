package com.techlab.proyecto_entrega_final.dto;

import java.math.BigDecimal;

public class ItemPedidoResponse {

    private Long id;
    private ProductoPedidoResponse producto;
    private int cantidadDeseada;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;

    public ItemPedidoResponse() {
    }

    public ItemPedidoResponse(Long id, ProductoPedidoResponse producto, int cantidadDeseada,
            BigDecimal precioUnitario, BigDecimal subtotal) {
        this.id = id;
        this.producto = producto;
        this.cantidadDeseada = cantidadDeseada;
        this.precioUnitario = precioUnitario;
        this.subtotal = subtotal;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ProductoPedidoResponse getProducto() {
        return producto;
    }

    public void setProducto(ProductoPedidoResponse producto) {
        this.producto = producto;
    }

    public int getCantidadDeseada() {
        return cantidadDeseada;
    }

    public void setCantidadDeseada(int cantidadDeseada) {
        this.cantidadDeseada = cantidadDeseada;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}
