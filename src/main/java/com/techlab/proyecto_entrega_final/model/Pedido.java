package com.techlab.proyecto_entrega_final.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "fecha")
    private LocalDateTime fecha;

    @Column(name = "total", precision = 12, scale = 2, nullable = false)
    private BigDecimal total = BigDecimal.ZERO;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = jakarta.persistence.FetchType.EAGER)
    private List<itemPedido> items = new ArrayList<>();

    public Pedido() {
        this.fecha = LocalDateTime.now();
    }

    public void agregarItem(itemPedido item) {
        item.setPedido(this);
        this.items.add(item);
        recalcularTotal();
    }

    public void confirmarPedido() {
        for (itemPedido item : items) {
            item.disminuirStock();
        }
        recalcularTotal();
    }

    public void recalcularTotal() {
        this.total = items.stream()
                .map(itemPedido::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() {
        return id;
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

    public List<itemPedido> getItems() {
        return items;
    }

    public void setItems(List<itemPedido> items) {
        this.items = items;
    }
}
