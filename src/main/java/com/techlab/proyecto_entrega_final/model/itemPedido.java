package com.techlab.proyecto_entrega_final.model;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "item_pedido")
public class itemPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id", nullable = false)
    @JsonIgnore
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    // La tabla tiene ambas columnas (cantidad y cantidad_deseada). Se mapean las dos
    // para evitar errores de constraint NOT NULL al insertar.
    @Column(name = "cantidad", nullable = false)
    private int cantidad;

    @Column(name = "cantidad_deseada", nullable = false)
    private int cantidadDeseada;

    @Column(name = "precio_unitario", precision = 12, scale = 2, nullable = false)
    private BigDecimal precioUnitario;

    @Column(name = "subtotal", precision = 12, scale = 2, nullable = false)
    private BigDecimal subtotal;

    public itemPedido() {
    }

    public itemPedido(Producto prod, int cantDeseada) {
        if (cantDeseada <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0.");
        }
        if (!prod.hayStock(cantDeseada)) {
            throw new com.techlab.proyecto_entrega_final.excepciones.StockInsuficienteException(
                    "No hay stock suficiente para el producto: " + prod.getNombre());
        }
        this.producto = prod;
        this.cantidadDeseada = cantDeseada;
        this.cantidad = cantDeseada;
        this.precioUnitario = prod.getPrecio();
        this.subtotal = calcularSubtotal();
    }

    public BigDecimal calcularSubtotal() {
        return this.precioUnitario.multiply(BigDecimal.valueOf(this.cantidadDeseada));
    }

    public void disminuirStock() {
        this.producto.descontarStock(this.cantidadDeseada);
    }

    public Long getId() {
        return id;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
        this.cantidadDeseada = cantidad;
    }

    public int getCantidadDeseada() {
        return cantidadDeseada;
    }

    public void setCantidadDeseada(int cantidadDeseada) {
        this.cantidadDeseada = cantidadDeseada;
        this.cantidad = cantidadDeseada;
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

    @Override
    public String toString() {
        return producto.toString() + " | cantidad deseada: " + this.cantidadDeseada + " | subtotal: " + this.subtotal;
    }
}
