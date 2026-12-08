package com.techlab.proyecto_entrega_final.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "item_pedido")
public class itemPedido{

     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "producto_id",
        nullable = false,
        columnDefinition = "INT UNSIGNED"
    )
    private Producto producto;
    

    private int cantidadDeseada; 
  
        @Column(
        name = "precio_unitario",
        precision = 12,
        scale = 2,
        nullable = false
    )
    private BigDecimal precioUnitario;

    @Column(
        name = "subtotal",
        precision = 12,
        scale = 2,
        nullable = false
    )
    private BigDecimal subtotal;

    public ItemPedido() {
    }


    public itemPedido(Producto prod, int cantDeseada){
        if(!prod.hayStock(cantDeseada)){
            throw new IllegalArgumentException("No hay stock suficiente.");
        }
        this.cantidadDeseada = cantDeseada; 
        this.producto = prod; 
    }

    public double costoItem(){
        return producto.getPrecio()*this.cantidadDeseada; 
    }

    public void disminuirStock(){
        if(this.producto.hayStock(this.cantidadDeseada)){
            this.producto.setStock(this.producto.getStockDisponible()-this.cantidadDeseada); 
        }
        
    }

    public String mostrarItem(){
        return this.producto.toString()+
                "| cantidad deseada: " + this.cantidadDeseada;              
    }

    public int getProductoId(){
        return this.producto.getId(); 
    }
    public void setProductoId(int id){
        this.producto.setId(id);
    }
}