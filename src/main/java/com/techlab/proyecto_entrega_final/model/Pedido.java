package com.techlab.proyecto_entrega_final.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.Collection;

@Entity
@Table(name = "pedidos")
public class Pedido {
    //private static int contador = 1; 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;


     @OneToMany(
        mappedBy = "pedido",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private Map<Integer, itemPedido> items; 

    public Pedido(){
        this.items = new HashMap<>();
    }

    public Pedido(Producto prod, int cantDeseada){
        this.items = new HashMap<>();
        this.agregarItem(prod, cantDeseada); 
    }

    public void agregarItem (Producto prod, int cantDeseada){
        itemPedido newItem = new itemPedido(prod, cantDeseada);
        newItem.setProductoId(contador);
        this.items.put(newItem.getProductoId(), newItem);
        contador ++; 
    }


    public itemPedido getProductItem(int id){
        return this.items.get(id); 
    }
    
    public void pedidoConfirmado(){
           for (itemPedido item : items.values()) {
                item.disminuirStock(); 
        }
    }
    public void mostrarPedidoTotal(){
        for (itemPedido item : items.values()) {
            System.out.println(item); 
        }
    }
    public void eliminarItem(int id){
        this.items.remove(id); 
    }
    public double costoTotalDelPedido(){
        return this.items.values().stream()
            .mapToDouble(itemPedido::costoItem) 
            .sum();
    }

}